# S3 Retriver

## Objetivo

O S3 Retriver lê um produto JSON de um objeto Amazon S3. A aplicação guarda o produto em cache local. Um cliente HTTP pode obter o produto pela API.

A aplicação verifica o ETag do objeto em intervalos regulares. Ela baixa o objeto quando o cache está vazio ou quando o ETag muda.

## Arquitetura

```mermaid
flowchart LR
    Client[Cliente HTTP] --> Controller[ProductController]
    Controller --> GetPort[GetProductUseCase]
    Scheduler[ProductSyncScheduler] --> SyncPort[SyncProductUseCase]
    GetPort --> UseCase[ProductUseCase]
    SyncPort --> UseCase
    UseCase --> CachePort[ProductCachePort]
    UseCase --> StoragePort[ProductStoragePort]
    CachePort --> CacheAdapter[CaffeineProductCacheAdapter]
    StoragePort --> S3Adapter[S3ProductStorageAdapter]
    CacheAdapter --> Cache[(Cache local Caffeine)]
    S3Adapter --> S3[(Amazon S3 ou LocalStack)]
```

`ProductUseCase` aplica as regras de leitura e sincronização. `CaffeineProductCacheAdapter` lê e grava o cache. `S3ProductStorageAdapter` lê os metadados e o conteúdo do objeto.

## Diagrama de classes

```mermaid
classDiagram
    direction LR

    class Product {
        <<record>>
        +String id
        +String name
        +String description
        +BigDecimal price
        +boolean active
    }

    class ProductCacheEntry {
        <<record>>
        +Product product
        +String eTag
        +Instant lastModified
    }

    class ProductObjectMetadata {
        <<record>>
        +String eTag
        +Instant lastModified
    }

    class GetProductUseCase {
        <<interface>>
        +Product getProduct()
    }

    class SyncProductUseCase {
        <<interface>>
        +void syncProduct()
    }

    class ProductCachePort {
        <<interface>>
        +Optional~ProductCacheEntry~ find()
        +void save(ProductCacheEntry entry)
    }

    class ProductStoragePort {
        <<interface>>
        +ProductObjectMetadata getMetadata()
        +Product getProduct(String expectedETag)
    }

    class ProductUseCase {
        +Product getProduct()
        +void syncProduct()
    }

    class CaffeineProductCacheAdapter {
        -Cache~String, ProductCacheEntry~ cache
        +Optional~ProductCacheEntry~ find()
        +void save(ProductCacheEntry entry)
    }

    class S3ProductStorageAdapter {
        -S3Client s3Client
        -ObjectMapper objectMapper
        -AppProperties properties
        +ProductObjectMetadata getMetadata()
        +Product getProduct(String expectedETag)
    }

    class ProductS3Dto {
        <<record>>
        +String id
        +String name
        +String description
        +BigDecimal price
        +boolean active
    }

    class ProductS3Mapper {
        <<utility>>
        +Product toDomain(ProductS3Dto dto)$
    }

    class ProductController {
        -GetProductUseCase getProductUseCase
        +ResponseEntity~ProductResponse~ getProduct()
    }

    class ProductSyncScheduler {
        -SyncProductUseCase syncProductUseCase
        +void syncProduct()
    }

    GetProductUseCase <|.. ProductUseCase
    SyncProductUseCase <|.. ProductUseCase
    ProductCachePort <|.. CaffeineProductCacheAdapter
    ProductStoragePort <|.. S3ProductStorageAdapter
    ProductUseCase --> ProductCachePort : usa
    ProductUseCase --> ProductStoragePort : usa
    ProductCacheEntry --> Product : contém
    S3ProductStorageAdapter ..> ProductS3Dto : lê JSON
    S3ProductStorageAdapter ..> ProductS3Mapper : chama
    ProductS3Mapper ..> Product : cria
    ProductController --> GetProductUseCase : chama
    ProductSyncScheduler --> SyncProductUseCase : chama
```

## Fluxo de leitura

```mermaid
flowchart TD
    Start[Cliente pede GET /api/v1/products] --> Find[Procurar produto no cache]
    Find --> Cached{Produto no cache?}
    Cached -->|Sim| ReturnCached[Retornar produto]
    Cached -->|Não| Lock[Obter bloqueio de atualização]
    Lock --> CheckAgain[Procurar produto no cache de novo]
    CheckAgain --> CachedAgain{Produto no cache?}
    CachedAgain -->|Sim| ReturnCached
    CachedAgain -->|Não| Head[Pedir metadados ao S3]
    Head --> Download[Baixar objeto com If-Match e ETag]
    Download --> Map[Converter JSON para Product]
    Map --> Save[Gravar produto e metadados no cache]
    Save --> ReturnLoaded[Retornar produto]
```

## Fluxo de sincronização

```mermaid
flowchart TD
    Start[Scheduler inicia sincronização] --> Head[Pedir metadados atuais ao S3]
    Head --> Compare[Comparar ETag atual com ETag no cache]
    Compare --> Same{ETags iguais?}
    Same -->|Sim| Done[Manter cache atual]
    Same -->|Não| Download[Baixar objeto com If-Match e ETag atual]
    Download --> Map[Converter JSON para Product]
    Map --> Save[Substituir entrada no cache]
```

O cache existe apenas no processo da aplicação. Cada réplica tem seu próprio cache. O bloqueio de atualização coordena chamadas dentro de uma instância.

## API

### Obter o produto

```http
GET /api/v1/products
```

Resposta de exemplo:

```json
{
  "id": "12345",
  "name": "Notebook",
  "description": "Notebook para desenvolvimento",
  "price": 5999.99,
  "active": true
}
```

O objeto S3 deve conter os campos `id`, `name`, `description`, `price` e `active`. O arquivo `src/main/resources/resource` contém um exemplo.

## Configuração

Defina estas variáveis de ambiente:

| Variável | Obrigatória | Valor padrão | Descrição |
|---|---|---|---|
| `S3_BUCKET` | Sim | Nenhum | Nome do bucket |
| `S3_OBJECT_KEY` | Sim | Nenhum | Chave do objeto JSON |
| `AWS_REGION` | Não | `sa-east-1` | Região AWS |
| `SERVER_PORT` | Não | `8080` | Porta HTTP |
| `S3_SYNC_INITIAL_DELAY` | Não | `0s` | Atraso antes da primeira sincronização |
| `S3_SYNC_FIXED_DELAY` | Não | `30s` | Atraso entre sincronizações |

Sem o perfil `local`, o AWS SDK usa a cadeia padrão de credenciais. Por exemplo, pode usar variáveis de ambiente, um perfil AWS ou uma role da infraestrutura. A identidade AWS precisa de `s3:HeadObject` e `s3:GetObject` para o objeto configurado.

O perfil `local` usa o endpoint `http://localhost:4566`, acesso path-style e as credenciais locais `test/test`. Estas credenciais são para desenvolvimento local.

## Infraestrutura local

O arquivo `docker-compose.yaml` inicia um container LocalStack. A configuração ativa o serviço S3 e publica a porta `4566` no host. O volume `localstack-data` mantém os dados do LocalStack entre reinícios do container.

Inicie o LocalStack:

```bash
docker compose up -d
```

## Infraestrutura Terraform

O arquivo `infra/main.tf` provisiona recursos no LocalStack. O provider AWS aponta para `http://localhost:4566` na região `sa-east-1`. O provider usa credenciais de desenvolvimento e ativa acesso S3 path-style. As validações de credenciais e de conta AWS ficam desativadas para uso com LocalStack.

O Terraform cria estes recursos:

| Recurso | Configuração |
|---|---|
| `aws_s3_bucket.my_bucket` | Bucket `my-bucket`; `force_destroy` está ativo |
| `aws_s3_object.my_object` | Objeto com chave `resource`; conteúdo vem de `src/main/resources/resource` |

O atributo `etag` do objeto usa o hash MD5 do arquivo local. O Terraform pode usar esse valor para detectar alterações no arquivo e atualizar o objeto.

Execute os comandos a partir da raiz do projeto:

```bash
cd infra
terraform init
terraform plan
terraform apply
```

Para remover os recursos criados pelo Terraform:

```bash
terraform destroy
```

`force_destroy` permite que o Terraform remova o bucket mesmo quando ele contém objetos. Use esta configuração apenas no ambiente local definido pelo projeto.

## Iniciar a aplicação com LocalStack

Depois de iniciar o LocalStack e aplicar o Terraform, configure as variáveis e inicie a aplicação.

Linux ou macOS:

```bash
export S3_BUCKET=my-bucket
export S3_OBJECT_KEY=resource
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

PowerShell:

```powershell
$env:S3_BUCKET = "my-bucket"
$env:S3_OBJECT_KEY = "resource"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

## Iniciar a aplicação com Amazon S3

Configure o bucket, a chave e a região. Configure também as credenciais AWS pelo método aprovado no ambiente.

```bash
export S3_BUCKET=meu-bucket
export S3_OBJECT_KEY=products/product.json
export AWS_REGION=sa-east-1
./mvnw spring-boot:run
```

## Actuator

A aplicação expõe estes endpoints:

- `GET /actuator/health`
- `GET /actuator/health/liveness`
- `GET /actuator/health/readiness`
- `GET /actuator/info`

A aplicação encerra de forma gradual. O timeout configurado é de 20 segundos.

## Testes

Execute os testes com Maven Wrapper:

```bash
./mvnw test
```

No PowerShell:

```powershell
.\mvnw.cmd test
```

Os testes cobrem os casos de uso, modelos, propriedades, configurações, adapters, mapper, controller, scheduler e filter. Os testes unitários usam mocks para dependências externas. Os testes de configuração usam contextos Spring limitados.

## Build

Crie o JAR:

```bash
./mvnw clean package
```

Inicie o JAR:

```bash
java -jar target/s3-retriver-0.0.1-SNAPSHOT.jar
```

Defina `S3_BUCKET` e `S3_OBJECT_KEY` antes de iniciar a aplicação. Para usar LocalStack, ative também o perfil `local`.

## Limites conhecidos

- Uma instância usa um bucket e uma chave de objeto.
- O cache é local à instância e é perdido quando a aplicação reinicia.
- Réplicas não compartilham o cache.
- O scheduler verifica alterações por polling.

## Parar o ambiente local

Pare o container LocalStack:

```bash
docker compose down
```

Pare o container e remova o volume de dados:

```bash
docker compose down -v
```

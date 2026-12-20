# S3 Retriver

Aplicação Spring Boot que lê um produto armazenado como JSON em um objeto do Amazon S3, mantém o conteúdo em cache local e disponibiliza o produto por HTTP.

O serviço consulta periodicamente o ETag do objeto. O JSON só é baixado novamente quando o ETag muda ou quando ainda não existe conteúdo em cache.

## Funcionalidades

- leitura de produto a partir do S3;
- cache em memória com Caffeine;
- sincronização automática por scheduler;
- proteção contra downloads concorrentes na mesma instância;
- validação condicional do download usando o ETag;
- endpoint HTTP para consultar o produto;
- suporte a AWS S3 e LocalStack;
- health checks pelo Actuator.

## Tecnologias

- Java 25;
- Spring Boot 4.1.4 e Spring Web MVC;
- AWS SDK for Java v2;
- Amazon S3/LocalStack;
- Caffeine;
- Maven e Terraform.

## Arquitetura

```mermaid
flowchart LR
    Client[Cliente HTTP] --> API[GET /api/v1/products]
    API --> Controller[ProductController]
    Controller --> UseCase[ProductUseCase]
    Scheduler[ProductSyncScheduler] --> Sync[SyncProductUseCase]
    Sync --> UseCase
    UseCase --> CachePort[ProductCachePort]
    UseCase --> StoragePort[ProductStoragePort]
    CachePort --> Cache[CaffeineProductCacheAdapter]
    StoragePort --> S3[S3ProductStorageAdapter]
    S3 --> Bucket[(Amazon S3 / LocalStack)]
```

O projeto separa domínio, casos de uso/portas e infraestrutura. `ProductUseCase` contém a regra de cache e sincronização; `S3ProductStorageAdapter` acessa o S3; `CaffeineProductCacheAdapter` mantém o valor em memória; `ProductController` expõe a API; e `ProductSyncScheduler` executa o polling periódico.

## Como o fluxo funciona

Na consulta HTTP, o serviço procura primeiro no cache. Se não encontrar o produto, consulta o metadata do objeto (`HEAD`), obtém o ETag, baixa o JSON usando `ifMatch`, converte-o para o domínio e salva o resultado.

Na sincronização automática, o ETag atual é comparado ao ETag armazenado. Se forem iguais, nenhum download é realizado; se forem diferentes, o produto é baixado e o cache é substituído. O cache é local ao processo, portanto cada réplica mantém sua própria cópia.

## Pré-requisitos

- JDK 25 no `PATH`;
- Maven 3.9+ ou o Maven Wrapper incluído;
- Docker e Docker Compose para execução local;
- AWS CLI para operações manuais no LocalStack;
- Terraform, caso queira provisionar o ambiente local automaticamente.

## Configuração

As configurações principais estão em `src/main/resources/application.yaml`:

| Variável | Obrigatória | Padrão | Descrição |
|---|---:|---|---|
| `SERVER_PORT` | não | `8080` | Porta HTTP |
| `S3_BUCKET` | sim | — | Nome do bucket |
| `S3_OBJECT_KEY` | sim | — | Chave do objeto do produto |
| `AWS_REGION` | não | `sa-east-1` | Região AWS |
| `S3_SYNC_INITIAL_DELAY` | não | `0s` | Atraso inicial do scheduler |
| `S3_SYNC_FIXED_DELAY` | não | `30s` | Intervalo entre sincronizações |

Em produção, o SDK usa a cadeia padrão de credenciais da AWS, como variáveis de ambiente, profile ou role da infraestrutura. A configuração local (`application-local.yaml`) aponta para `http://localhost:4566` e usa `test/test`.

## Execução local com LocalStack

### 1. Iniciar o S3 local

```bash
docker compose up -d
```

O LocalStack ficará disponível em `http://localhost:4566`.

### 2. Criar o bucket e publicar o objeto

Com Terraform:

```bash
cd infra
terraform init
terraform apply
cd ..
```

Ou manualmente com AWS CLI:

```bash
aws s3api create-bucket --endpoint-url=http://localhost:4566 --bucket my-bucket --region sa-east-1 --create-bucket-configuration LocationConstraint=sa-east-1
aws s3api put-object --endpoint-url=http://localhost:4566 --bucket my-bucket --key resource --body src/main/resources/resource
```

Para listar os objetos:

```bash
aws s3api list-objects-v2 --endpoint-url=http://localhost:4566 --bucket my-bucket
```

### 3. Iniciar a aplicação

Linux/macOS:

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

## Execução com AWS S3

```bash
export S3_BUCKET=meu-bucket
export S3_OBJECT_KEY=products/product.json
export AWS_REGION=sa-east-1
./mvnw spring-boot:run
```

O principal da aplicação precisa de `s3:HeadObject` e `s3:GetObject` para o objeto configurado.

## API

### Consultar produto

```http
GET /api/v1/products
```

Exemplo de resposta `200 OK`:

```json
{
  "id": "12345",
  "name": "Notebook",
  "description": "Notebook para desenvolvimento",
  "price": 5999.99,
  "active": true
}
```

O JSON no S3 deve possuir `id`, `name`, `description`, `price` e `active`. Um exemplo está em `src/main/resources/resource`.

## Actuator

Os endpoints web expostos atualmente são:

```text
GET /actuator/health
GET /actuator/health/liveness
GET /actuator/health/readiness
GET /actuator/info
```

O serviço usa shutdown graceful com timeout de 20 segundos.

## Testes

```bash
./mvnw test
```

Ou:

```bash
mvn test
```

Atualmente existe um teste de carregamento do contexto. O comportamento de cache, sincronização, integração com S3 e contrato HTTP deve ser coberto com testes unitários e de integração à medida que a aplicação evoluir.

## Build e execução do JAR

```bash
./mvnw clean package
java -jar target/s3-retriver-0.0.1-SNAPSHOT.jar
```

Antes de iniciar o JAR, defina `S3_BUCKET` e `S3_OBJECT_KEY` e forneça as credenciais AWS necessárias.

## Limitações atuais

- atende um único produto/objeto configurado por instância;
- o cache é somente em memória e é perdido ao reiniciar;
- não há cache compartilhado entre réplicas;
- o tratamento de erros HTTP ainda depende do comportamento padrão do Spring;
- o scheduler faz polling periódico do metadata do objeto.

## Desenvolvimento local

Para parar o LocalStack:

```bash
docker compose down
```

Para remover também os dados persistidos:

```bash
docker compose down -v
```

O arquivo `infra/main.tf` cria o bucket `my-bucket` e publica `resource` a partir de `src/main/resources/resource`.

terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.75.0"
    }
  }
}

provider "aws" {
  region                      = "sa-east-1"
  access_key                  = "test"
  secret_key                  = "test"
  skip_credentials_validation = true
  skip_metadata_api_check     = true
  skip_requesting_account_id  = true
  s3_use_path_style           = true

  endpoints {
    s3 = "http://localhost:4566"
  }

  default_tags {
    tags = {
      Project   = "S3 Retriver"
      ManagedBy = "Terraform"
    }
  }
}

locals {
  file_path = "${path.root}/../src/main/resources/resource"
}

resource "aws_s3_bucket" "my_bucket" {
  bucket        = "my-bucket"
  force_destroy = true
}

resource "aws_s3_object" "my_object" {
  bucket = aws_s3_bucket.my_bucket.id
  key    = "resource"
  source = local.file_path
  etag   = filemd5(local.file_path)
}

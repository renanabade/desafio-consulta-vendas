# Desafio: Consulta vendas

Desafio do curso Java Spring Professional, da [DevSuperior](https://devsuperior.com.br), feito a partir do projeto base [devsuperior/desafio-consulta-vendas](https://github.com/devsuperior/desafio-consulta-vendas).

O sistema tem vendas (`Sale`) e vendedores (`Seller`): cada venda é de um vendedor, e um vendedor pode ter várias vendas. O desafio consiste em implementar as duas consultas abaixo com JPQL.

## Relatório de vendas

`GET /sales/report?minDate=2022-05-01&maxDate=2022-05-31&name=odinson`

Listagem paginada com id, data, valor e nome do vendedor. Aceita também um trecho do nome do vendedor em `name`.

## Sumário de vendas por vendedor

`GET /sales/summary?minDate=2022-01-01&maxDate=2022-06-30`

Soma das vendas de cada vendedor no período.

## Parâmetros

Todos são opcionais:

- `maxDate`: se não informada, é a data atual
- `minDate`: se não informada, é um ano antes da data final
- `name`: se não informado, é o texto vazio

## Como executar

Requisito: Java 21 ou superior.

```bash
./mvnw spring-boot:run
```

# Read Me First

TP GRUPO 02 INGENIERÍA DE SOFTWARE I

## Links útiles
* [Lucid (mapas de empatía + user persona + historias de usuario)](https://lucid.app/lucidspark/097bc07e-33a5-4ca7-81cb-a287f513b7f7/edit?invitationId=inv_4da41e74-5cb4-40a3-8271-80aae15f0113&page=0_0)
* [Lucid (modelo de arquitectura) (pendiente a revisión)](https://lucid.app/lucidchart/5c82b261-f651-4132-9944-1e975860ce97/edit?view_items=eQ-U9ivmD5qV&invitationId=inv_91b12ad0-28ad-4943-9ee4-c5d9a0137ecd)
* [Lucid (modelo de dominio)](https://lucid.app/lucidchart/9c3082e5-afbf-40e7-812a-bc3bb3a62038/edit?invitationId=inv_6f48d42f-865d-4e62-88c9-4a49e2147d15&page=0_0)
* [Proyecto de Jira](https://bskorokhod.atlassian.net/jira/software/projects/G02/boards/34)
* [Roles de integrantes](https://docs.google.com/spreadsheets/d/1nNN3aalCnmrsmzeDHoR7umekSY2NNpouln6bVPyo8pI/)
* [Log de Sprints](https://docs.google.com/document/d/1uGIFkgFbt4TYdaPm5kh46Ortl3wO67jZMkKkZ9WD5nE/)
* [Endpoints de la API](https://www.notion.so/Endpoints-API-G02-2806f2351c4f80758f41f0f303bd948b?source=copy_link) 
* [Resultados de los Tests](https://docs.google.com/document/d/14_GOBH4vpg-21AqLnnFTfknIS9y1P1VIiXu-7I21FNE/edit?usp=sharing)
* [Collection de Postman](https://app.getpostman.com/join-team?invite_code=0f78f2156c9a122c21934ee7f29be86499c9f0bbdeda156ce1b70c329a46e1e1&target_code=98cfb983c7f02cefcabde49840f64d32)
* [Informe](https://docs.google.com/document/d/1tdD52WQqx9ogzuyDsE5loMLka3RDPhUO6vbfMq15MJw/edit?usp=sharing)

### Informes de Cobertura de Tests generados por IntelliJ
* [Coverage al 22/10/25](docs/coverage_reports/Coverage_Report_22_10_25/index.html)

## Subprojects

### [Backend](./backend/README.md)

Java/Spring Boot project used to implement the domain logic

### [Frontend](./frontend/README.md)

Typescript/React project used to present an user-friendly way to interact with the business logic

### [Ingress](./ingress/README.md)

Docker only. Redirects http requests to other containers depending on its configuration

Used to have multiple containers under a single http domain

## Docker

Docker is an abstraction layer that allows applications to run in a loosely isolated context called a container

Install docker and docker-compose following the instructions in https://docs.docker.com/get-docker/

Every project has a Dockerfile that specifies how its code should be run

### Running

To run the whole system in docker compose

1. Review the environment variables in .env

2. Start the system
   ```bash
   docker compose up -d --build --remove-orphans
   ```

## CI/CD

This project is designed to deploy to a server we have in the cloud

![Server layout, showing how all the containers nest](docs/server.png)


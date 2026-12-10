# API de artigos

Backend Spring Boot 3 / Java 21. Os endpoints são `GET /artigos`, `POST /artigos` e `DELETE /artigos/{id}`. Todos exigem um access token JWT emitido pelo Auth0 para a audiência configurada.

## Auth0

No mesmo tenant, crie uma API com o Identifier escolhido para `AUTH0_AUDIENCE` (neste deploy, `https://api.sub`). Ative RBAC e a inclusão de permissões no access token. Cadastre as permissões `read:artigos`, `create:artigos` e `delete:artigos`. Atribua `read:artigos` ao papel de leitor e as três permissões ao papel de administrador. Os nomes das permissões precisam corresponder exatamente aos da API.

Configure uma aplicação Single Page Application separada para o cliente web e use essa audiência ao pedir o access token. O endpoint de criação lê o e-mail da claim `AUTH0_AUDIENCE/email` no access token. Como o Auth0 não inclui essa claim automaticamente, configure uma **Post Login Action** no tenant, com este código (ajuste o namespace se mudar a audiência):

```js
exports.onExecutePostLogin = async (event, api) => {
  if (event.authorization && event.user.email) {
    api.accessToken.setCustomClaim('https://api.sub/email', event.user.email);
  }
};
```

Publique a Action no fluxo Login. O e-mail enviado no corpo da requisição é ignorado; o backend usa apenas o do token. Para produção, defina `AUTH0_ISSUER_URI` como o Domain do tenant, com `https://` (barra final opcional), e `AUTH0_AUDIENCE` como o Identifier da API, sem barra adicional.

## Desenvolvimento local

Use Java 21 e Maven instalado. Defina `AUTH0_ISSUER_URI` e `AUTH0_AUDIENCE` no ambiente e execute `mvn spring-boot:run`. Sem `SPRING_DATASOURCE_URL`, a aplicação usa H2 em memória. O banco local perde os dados ao encerrar o processo. `FRONTEND_ORIGIN` aceita uma ou mais origens completas, separadas por vírgula; o valor padrão é `http://localhost:5500`.

Exemplo de criação, com token de administrador:

```http
POST /artigos
Authorization: Bearer <access-token>
Content-Type: application/json

{"titulos":"Exemplo","descricao":"Texto do artigo","prioridade":5}
```

`prioridade` deve estar entre 0 e 10. A listagem exige `read:artigos`; a criação exige `create:artigos`; a exclusão exige `delete:artigos`.

## Deploy na EC2

O arquivo `deploy/compose.yaml` inicia PostgreSQL e a API. Copie `.env.example` para um arquivo privado, preencha os valores reais e mantenha esse arquivo fora do repositório. No servidor, o workflow espera `/etc/artigos-api.env` com as seis variáveis do exemplo. O PostgreSQL usa volume persistente. A API publica a porta 80 da máquina; a configuração de HTTPS e exposição pública fica a cargo da infraestrutura do ambiente. Não exponha a porta do PostgreSQL.

Para o workflow GitHub Actions em `master`, configure os secrets `EC2_HOST`, `EC2_USER`, `EC2_SSH_KEY` e `EC2_KNOWN_HOSTS`. O deploy também exige Docker e Docker Compose na EC2. O workflow empacota, executa os testes, constrói a imagem e envia imagem e Compose por SSH. O arquivo `/etc/artigos-api.env` precisa existir antes do primeiro deploy.

## Limites atuais

Este repositório prepara somente o backend. Ele ainda depende da configuração real do tenant Auth0 e do ambiente de deploy. A integração com o frontend deve usar as rotas e permissões acima; o frontend não foi alterado nesta entrega.

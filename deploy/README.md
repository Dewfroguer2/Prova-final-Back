# Deploy automático da API na EC2

O workflow `.github/workflows/deploy.yml` roda quando há push na branch `master` e também por **Actions → Run workflow**. Ele testa, empacota, cria a imagem Docker, a envia por SSH e sobe API + PostgreSQL via Compose.

O Compose usa o projeto isolado `prova-final-artigos` e publica a API na porta 80. O deploy recria apenas os contêineres desse projeto; não interfere em outros projetos Docker da EC2. A API e o PostgreSQL têm limites de memória para dividir a máquina com serviços existentes.

## Preparar a máquina

1. Crie uma EC2 Ubuntu com espaço suficiente para Ubuntu, Docker, imagem Java e volume PostgreSQL. Anote o **Public IPv4 address**. Se ele puder mudar, atualize `EC2_HOST` no GitHub e `API_ORIGIN` na Vercel após a mudança.
2. Instale Docker Engine e Compose Plugin conforme a documentação oficial Docker. Confira `sudo docker version` e `sudo docker compose version`. O workflow também precisa que `curl` esteja instalado na máquina.
3. No Security Group, permita SSH a partir do executor de deploy e HTTP na porta 80 para a função da Vercel alcançar a API. Não exponha a porta 5432 do PostgreSQL. GitHub-hosted runners usam IPs variáveis; para restringir SSH a um IP fixo, use um runner próprio ou outro acesso controlado.
4. Crie o arquivo privado **na EC2**:

   ```sh
   sudo install -m 600 -o root -g root /dev/null /etc/artigos-api.env
   sudo nano /etc/artigos-api.env
   ```

   Use `.env.example` como modelo e preencha `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `AUTH0_ISSUER_URI`, `AUTH0_AUDIENCE` e `FRONTEND_ORIGIN`. O banco é criado pelo contêiner PostgreSQL na primeira inicialização. Este arquivo não vai para o GitHub.

## Secrets do repositório GitHub

Em **Settings → Secrets and variables → Actions → New repository secret**, cadastre:

| Secret | Valor |
| --- | --- |
| `EC2_HOST` | IP público ou hostname atual da EC2, sem protocolo |
| `EC2_USER` | Usuário SSH, normalmente `ubuntu` |
| `EC2_SSH_KEY` | Chave SSH privada autorizada para esse usuário, com as linhas BEGIN/END |
| `EC2_KNOWN_HOSTS` | Linha verificada de `known_hosts` para o hostname/IP da EC2 |

Para produzir `EC2_KNOWN_HOSTS`, use `ssh-keyscan -H IP_DA_EC2` em uma máquina confiável e confira a impressão digital com a chave de host apresentada pela EC2 antes de salvar. Não inclua a chave privada no repositório.

## Primeiro deploy e checagem

1. Envie as alterações do backend para `master`. O push inicia o workflow. Sem os secrets ou sem `/etc/artigos-api.env`, o job falha de modo explícito.
2. Acompanhe **GitHub → Actions → Deploy API to AWS EC2**. No final, o workflow exige HTTP **401** em `http://127.0.0.1/artigos` dentro da EC2, confirmando que a API subiu e protege a rota.
3. De fora da máquina, `curl -i http://IP_DA_EC2/artigos` também deve retornar **401**. Na Vercel, `/api/artigos` deve devolver o mesmo resultado sem token.

O Compose monta um volume persistente para PostgreSQL. Não apague o volume para fazer redeploy.

**Transporte:** com uma EC2 acessada por HTTP, o token enviado pela função Vercel passa sem TLS no trecho até a EC2. Para produção com dados reais, configure uma origem HTTPS confiável e atualize `API_ORIGIN` na Vercel.

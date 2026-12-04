# Accuracy — Educação Financeira e Simulação de Investimentos

## Sobre o projeto

O **Accuracy** é uma plataforma de educação financeira e simulação de investimentos, desenvolvida como projeto de Trabalho de Conclusão de Curso (TCC) do curso técnico.

O principal objetivo é tornar a educação financeira mais acessível, proporcionando uma experiência simples e intuitiva para pessoas que desejam aprender sobre o mercado financeiro, organizar suas finanças e compreender melhor o funcionamento dos investimentos.

A plataforma permite que os usuários explorem diferentes modalidades de investimento, realizem simulações utilizando um saldo fictício e acompanhem o desempenho de seus ativos por meio de cotações atualizadas através da API da [brapi](https://brapi.dev/).

O ecossistema Accuracy é composto por três partes principais:

- **Aplicativo Android:** experiência mobile para gerenciamento financeiro e acompanhamento de investimentos.
    
- **Website:** interface web para acesso às funcionalidades da plataforma.
    
- **API própria:** responsável pela comunicação entre as interfaces, as regras de negócio e o banco de dados, além da integração com serviços externos.
    

## Funcionalidades

O Accuracy reúne ferramentas de educação financeira, organização pessoal e simulação de investimentos.

### Gestão financeira

- Cadastro e autenticação de usuários.
    
- Gerenciamento de perfil.
    
- Saldo fictício para simulações de investimentos.
    
- Adição de saldo para realização de aportes.
    
- Criação e gerenciamento de carteiras de investimentos.
    
- Definição de metas financeiras para cada carteira.
    
- Organização do histórico de movimentações.
    
- Registro de compras, vendas e outras movimentações relacionadas aos investimentos.
    
- Acompanhamento do patrimônio e da rentabilidade das carteiras.
    

### Investimentos e mercado financeiro

A plataforma contempla diferentes modalidades de investimento:

- Ações.
    
- Fundos de Investimento Imobiliário (FIIs).
    
- Renda Fixa.
    
- Criptomoedas.
    
- Moedas estrangeiras, como Dólar e Euro.
    
- Tesouro Direto.
    

Entre os recursos relacionados ao mercado financeiro estão:

- Consulta de ativos disponíveis.
    
- Acompanhamento de cotações atualizadas.
    
- Visualização da evolução dos investimentos.
    
- Simulação de operações utilizando saldo fictício.
    
- Acompanhamento de lucros e prejuízos.
    
- Organização dos ativos por carteiras.
    

### Educação financeira

Para complementar a experiência de aprendizado, o Accuracy também conta com recursos educacionais:

- Playlists de vídeos organizadas por modalidade de investimento.
    
- Conteúdos separados por assuntos e níveis de conhecimento.
    
- Notícias relacionadas ao mercado financeiro.
    
- Informações que podem auxiliar o usuário a compreender acontecimentos que influenciam o mercado.
    

### Metas financeiras

O usuário pode estabelecer objetivos financeiros para suas carteiras, definindo quanto pretende investir periodicamente.

Com isso, a plataforma auxilia na organização dos aportes e no acompanhamento do progresso em relação às metas estabelecidas.

> **Importante:** o saldo utilizado na plataforma é fictício e destinado exclusivamente a fins educacionais e de simulação. O Accuracy não realiza operações financeiras reais.

## Tecnologias utilizadas

O projeto utiliza diferentes tecnologias para desenvolver suas interfaces, estruturar a comunicação entre os serviços e disponibilizar informações do mercado financeiro.

### Aplicativo Android

|Tecnologia|Utilização|
|---|---|
|Java|Desenvolvimento da aplicação Android|
|Kotlin|Recursos e componentes Android|
|XML|Construção das interfaces|
|Android SDK|Plataforma de desenvolvimento|
|Retrofit|Comunicação com a API|
|Gson|Conversão de dados JSON|
|Material Components|Componentes visuais|
|RecyclerView|Exibição de listas|
|Glide|Carregamento de imagens|
|Vico|Visualização de gráficos|
|Firebase Cloud Messaging|Notificações push|

### Website

|Tecnologia|Utilização|
|---|---|
|HTML5|Estrutura das páginas|
|CSS3|Estilização e responsividade|
|JavaScript|Interatividade e funcionalidades|

### Backend e serviços externos

|Tecnologia/Serviço|Utilização|
|---|---|
|PHP|Desenvolvimento da API própria|
|PostgreSQL/Supabase|Persistência de dados|
|Supabase|Serviços de banco de dados|
|JWT|Autenticação e autorização|
|Retrofit|Comunicação entre aplicativo e API|
|brapi|Consulta de informações e cotações de ativos|
|Firebase|Serviços de notificações|

## Arquitetura do projeto

O Accuracy foi desenvolvido buscando uma arquitetura organizada, modular e preparada para facilitar manutenções e futuras expansões.

A comunicação entre as interfaces e o banco de dados é intermediada por uma API própria. Dessa forma, o aplicativo e o website não precisam acessar diretamente o banco de dados.

A API concentra as regras de negócio, validações, autenticação, processamento das solicitações e comunicação com serviços externos.

### Fluxo de comunicação

```
       APLICATIVO ANDROID
              |
              |
              |
              v
        API PRÓPRIA
              |
       +------+------+
       |             |
       v             v
  BANCO DE DADOS   BRAPI
       |             |
       v             v
  Dados do       Cotações e
  usuário        informações
                 de ativos
```

Essa organização permite que novas funcionalidades sejam adicionadas sem exigir que toda a estrutura da aplicação seja modificada.

### Organização do aplicativo Android

O código-fonte do aplicativo está organizado em pacotes, separando responsabilidades:

```
app/
└── src/
    └── main/
        ├── java/
        │   └── com/example/accurancymobileapp/
        │       ├── activities/
        │       ├── adapter/
        │       ├── fragments/
        │       ├── model/
        │       ├── network/
        │       ├── notifications/
        │       ├── response/
        │       ├── ui/
        │       └── utils/
        │
        └── res/
            ├── anim/
            ├── color/
            ├── drawable/
            ├── layout/
            ├── menu/
            ├── mipmap/
            ├── values/
            └── xml/
```

**Responsabilidades dos principais pacotes:**

- `activities`: telas e fluxos principais da aplicação.
    
- `adapter`: adaptadores utilizados para apresentar coleções de dados.
    
- `fragments`: componentes de interface reutilizáveis.
    
- `model`: modelos e entidades utilizados pela aplicação.
    
- `network`: configuração e comunicação com a API.
    
- `notifications`: gerenciamento de notificações.
    
- `response`: estruturas utilizadas para interpretar as respostas da API.
    
- `ui`: componentes e recursos relacionados à interface.
    
- `utils`: funções auxiliares e ferramentas compartilhadas.
    

## Como executar o aplicativo

### Pré-requisitos

Para executar o aplicativo corretamente, é necessário ter acesso aos dois repositórios:

|Projeto|Repositório|
|---|---|
|Aplicativo Android|[Accurancy-tec/accuracyApp](https://github.com/Accurancy-tec/accuracyApp)|
|API|[Accurancy-tec/accuracyAppApi](https://github.com/Accurancy-tec/accuracyAppApi)|

### 1. Clonar os repositórios

```
git clone https://github.com/Accurancy-tec/accuracyApp.git
```

```
git clone https://github.com/Accurancy-tec/accuracyAppApi.git
```
### 2. Abrir o projeto

Abra a pasta clonada no Android Studio e aguarde a sincronização do Gradle e o download das dependências.

### 3. Executar a API utilizando Docker

Com o Docker instalado e em execução, dentro da pasta da API, execute:

```bash
docker build -t accuracy-api .
```

Depois, inicie o container:

```bash
docker run -d \
  --name accuracy-api \
  --env-file .env \
  -p 8080:80 \
  accuracy-api
```

A API ficará disponível localmente em:

```text
http://localhost:8080/
```

Para verificar se está funcionando, acesse:

```text
http://localhost:8080/saude
```

Esse endpoint realiza uma verificação da API e da conexão com o banco de dados.

**Comandos úteis do Docker:**

```bash
# Verificar os containers em execução
docker ps

# Consultar os logs da API
docker logs accuracy-api

# Parar a API
docker stop accuracy-api

# Iniciar novamente
docker start accuracy-api

# Remover o container
docker rm -f accuracy-api
```

Para mais informações sobre a configuração e execução da API, consulte o [repositório da Accuracy API](https://github.com/Accurancy-tec/accuracyAppApi).

### 4. Configurar a URL da API no aplicativo

O aplicativo utiliza o `BuildConfig.API_URL` para definir o endereço da API.

Atualmente, a configuração do projeto diferencia os ambientes de execução:

- **Debug:** `http://10.0.2.2:8080/`
    
- **Release:** `https://accuracyappapi-pwuy.onrender.com/`
    

A URL `10.0.2.2` é utilizada pelo emulador Android para acessar o computador hospedeiro. Portanto, ela funciona quando a API está sendo executada localmente na porta 8080.

Se estiver utilizando um dispositivo Android físico, será necessário substituir `10.0.2.2` pelo endereço IP local do computador que está executando a API. O celular e o computador também precisam estar na mesma rede.

A configuração pode ser encontrada no arquivo:

```text
app/build.gradle.kts
```

Exemplo para execução local no emulador:

```kotlin
debug {
    buildConfigField(
        "String",
        "API_URL",
        "\"http://10.0.2.2:8080/\""
    )
}
```

Se a API estiver hospedada em outro endereço, atualize a URL correspondente ao ambiente desejado.

### 5. Configurar o Firebase (opcional)

O projeto possui integração com Firebase Cloud Messaging para o envio de notificações.

Para habilitar essa integração, obtenha o arquivo `google-services.json` do projeto Firebase correspondente e coloque-o dentro da pasta:

```text
app/google-services.json
```

O projeto está configurado para permitir a compilação sem esse arquivo, mas a integração com o Firebase ficará desativada.

### 5. Executar o aplicativo

No Android Studio:

1. Selecione a configuração de execução do módulo `app`.
    
2. Escolha um emulador ou dispositivo Android.
    
3. Aguarde a compilação.
    
4. Clique em **Run** para iniciar a aplicação.
    

## Configurações técnicas

|Configuração|Valor|
|---|---|
|Application ID|`com.example.accurancymobileapp`|
|Min SDK|26|
|Target SDK|36|
|Compile SDK|37|
|Java Compatibility|Java 11|
|Version Name|4.4.0|
|Version Code|40400|

## Integrações externas

### brapi

A [brapi](https://brapi.dev/) é utilizada como fonte de informações do mercado financeiro.

Por meio dessa integração, o Accuracy consegue consultar cotações e informações de ativos, permitindo apresentar dados atualizados aos usuários.

A comunicação com o serviço externo é realizada pela API própria, evitando que as interfaces precisem integrar diretamente com a brapi.

### Firebase

O Firebase Cloud Messaging é utilizado para disponibilizar a infraestrutura de notificações push do aplicativo Android.

## Objetivos do projeto

O Accuracy foi idealizado com os seguintes objetivos:

- Incentivar a educação financeira.
    
- Tornar o conhecimento sobre investimentos mais acessível.
    
- Permitir que iniciantes explorem o mercado financeiro sem utilizar dinheiro real.
    
- Incentivar o planejamento e a organização financeira.
    
- Disponibilizar informações sobre diferentes modalidades de investimento.
    
- Desenvolver uma plataforma modular, organizada e preparada para futuras expansões.
    

## Considerações finais

O Accuracy representa a aplicação prática dos conhecimentos adquiridos durante o curso técnico, reunindo desenvolvimento mobile, desenvolvimento web, integração de sistemas, bancos de dados e consumo de APIs externas.

Mais do que uma ferramenta de simulação, o projeto busca incentivar uma relação mais consciente das pessoas com o dinheiro, demonstrando que aprender sobre investimentos pode ser uma experiência acessível, prática e intuitiva.

---

**Accuracy — Educação financeira ao alcance de todos.**

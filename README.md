# MyVitta API 🏥

O **MyVitta** é uma API REST moderna de Gestão Clínica e Prontuário Digital desenvolvida com **Java 21** e **Spring Boot**. O projeto foi projetado com uma arquitetura híbrida de persistência e integração assíncrona orientada a eventos para garantir robustez, alto desempenho e flexibilidade.

---

## Tecnologias Utilizadas

* **Linguagem:** Java 21
* **Framework Principal:** Spring Boot 4.x
* **Banco Relacional:** MySQL (com Spring Data JPA) — para dados estruturados e de relacionamento rígido.
* **Banco Não-Relacional:** MongoDB (com Spring Data MongoDB) — para dados clínicos altamente dinâmicos.
* **Mensageria:** RabbitMQ (com Spring AMQP) — para despacho de eventos assíncronos.
* **Segurança:** Spring Security & JWT (Json Web Token) — para autenticação e autorização stateless.
* **Simplificação de Código:** Project Lombok
* **Validação:** Jakarta Bean Validation (ex: validação robusta de CPF, e-mails, etc.).

---

## Arquitetura do Sistema

### Persistência Híbrida (MySQL + MongoDB)
* **MySQL:** Armazena dados administrativos e operacionais que necessitam de forte consistência relacional e transacional (ACID).
  * *Entidades:* `Usuario` (credenciais criptografadas), `Paciente` (dados pessoais) e `Consulta` (datas, médicos e agendas).
* **MongoDB:** Usado para armazenar prontuários e resultados de exames (`Exame`). Como laudos médicos possuem estruturas dinâmicas que variam drasticamente conforme o laboratório ou especialidade, o formato documental do MongoDB (JSON/BSON) permite salvar campos livres (usando mapas dinâmicos chave-valor) sem engessar a base de dados.

### Arquitetura Orientada a Eventos (RabbitMQ)
O sistema publica mensagens em um Direct Exchange (`myvitta.exchange`) para notificar outros microserviços de forma assíncrona sobre as principais operações. As filas e rotas configuradas são:
* **Fila `myvitta.exames.queue` (rota `exame.registrado`):** Notifica quando um novo laudo de exame é cadastrado.
* **Fila `myvitta.consultas.queue` (rota `consulta.agendada`):** Notifica o agendamento de uma consulta (pode disparar envio de SMS/E-mail de boas-vindas).
* **Fila `myvitta.consultas.status.queue` (rotas `consulta.confirmada` e `consulta.cancelada`):** Notifica alterações na agenda (pode disparar estornos ou cobranças no sistema financeiro).

---

## Como Executar o Projeto

### Pré-requisitos
1. **Java JDK 21** instalado.
2. **MySQL** em execução.
3. **MongoDB** em execução.
4. **RabbitMQ** em execução.

### Configurações de Conexão (.env)
A API lê todas as suas configurações de conexão a partir de variáveis de ambiente. Um template contendo todas as variáveis suportadas está disponível no arquivo [.env.example] na raiz do projeto.

Para configurar o seu ambiente:
1. Copie o arquivo `.env.example` criando um arquivo chamado `.env` na raiz do projeto:
   ```bash
   cp .env.example .env
   ```
2. Abra o arquivo `.env` e configure os acessos de acordo com suas credenciais locais do MySQL, MongoDB e RabbitMQ.

As variáveis de ambiente configuráveis e mapeadas no [application.yaml](/src/main/resources/application.yaml) são:
* `SERVER_PORT`: Porta de execução da API (padrão: `8080`).
* `JWT_SECRET`: Chave secreta de criptografia e validação dos tokens JWT.
* `SPRING_DATASOURCE_URL`: URL JDBC de conexão ao banco MySQL.
* `SPRING_DATASOURCE_USERNAME`: Usuário do banco MySQL.
* `SPRING_DATASOURCE_PASSWORD`: Senha do banco MySQL.
* `SPRING_DATA_MONGODB_URI`: String de conexão URI para o banco MongoDB.
* `SPRING_RABBITMQ_HOST`: Endereço/host do broker RabbitMQ.
* `SPRING_RABBITMQ_PORT`: Porta de conexão do broker RabbitMQ (padrão: `5672`).
* `SPRING_RABBITMQ_USERNAME`: Usuário de autenticação do RabbitMQ.
* `SPRING_RABBITMQ_PASSWORD`: Senha de autenticação do RabbitMQ.

### Executando
Na pasta raiz do projeto, execute o comando correspondente ao seu sistema operacional:
```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

---

## Documentação dos Endpoints (API)

Todas as requisições privadas exigem o cabeçalho HTTP `Authorization: Bearer <SEU_TOKEN_JWT>`.

### Endpoints Públicos (Autenticação)

#### 1. Registrar Novo Usuário
* **POST** `/registrar`
* **Payload:**
  ```json
  {
    "login": "admin",
    "senha": "senhaSegura123"
  }
  ```

#### 2. Efetuar Login
* **POST** `/login`
* **Payload:**
  ```json
  {
    "login": "admin",
    "senha": "senhaSegura123"
  }
  ```
* **Resposta:**
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJteXZpdHRhLWFwaSIsInN1YiI6ImFkbWluIi..."
  }
  ```

---

### Endpoints Protegidos (Requer Token JWT)

#### Módulo de Pacientes
* **POST** `/pacientes` - Cadastrar Paciente (Valida CPF e campos obrigatórios).
  * **Payload:**
    ```json
    {
      "nome": "João da Silva",
      "cpf": "753.116.320-97",
      "dataNascimento": "1990-05-20",
      "email": "joao@email.com",
      "telefone": "11999999999"
    }
    ```
* **GET** `/pacientes` - Listar todos os pacientes.
* **GET** `/pacientes/{id}` - Buscar paciente por ID.
* **PUT** `/pacientes/{id}` - Atualizar dados do paciente.
* **DELETE** `/pacientes/{id}` - Remover paciente.

#### Módulo de Consultas
* **POST** `/api/consultas` - Agendar nova consulta (*dispara evento `consulta.agendada`*).
  * **Payload:**
    ```json
    {
      "pacienteId": 1,
      "nomeMedico": "Dr. Carlos",
      "especialidade": "Cardiologia",
      "dataHorario": "2026-07-25T14:30:00",
      "observacoes": "Consulta de rotina"
    }
    ```
* **GET** `/api/consultas/paciente/{pacienteId}` - Listar consultas de um paciente.
* **PUT** `/api/consultas/{id}/ativar` - Reativar/confirmar consulta (*dispara evento `consulta.confirmada`*).
* **PUT** `/api/consultas/{id}/inativar` - Cancelar consulta (*dispara evento `consulta.cancelada`*).

#### Módulo de Exames e Laudos (MongoDB)
* **POST** `/api/exames` - Registrar laudo de exame (*dispara evento `exame.registrado`*).
  * **Payload:**
    ```json
    {
      "pacienteId": 1,
      "consultaId": 1,
      "tipoExame": "Hemograma Completo",
      "dataRealizacao": "2026-07-05",
      "clinicaLaboratorio": "Laboratório Central",
      "resultadosDetalhes": {
        "plaquetas": "150.000 uL",
        "hemoglobina": "14.2 g/dL",
        "glicose": "92 mg/dL"
      }
    }
    ```
* **GET** `/api/exames/paciente/{pacienteId}` - Buscar histórico de exames de um paciente.
* **DELETE** `/api/exames/{id}` - Remover laudo.

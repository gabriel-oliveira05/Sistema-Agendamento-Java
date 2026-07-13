# 📅 Sistema de Agendamento

Sistema de agendamento via terminal, desenvolvido em Java com integração ao SQL Server através de JDBC. Permite o gerenciamento completo de clientes, serviços e horários — pensado inicialmente para pequenos negócios de beleza (salões, estúdios de cílios/sobrancelha) que ainda organizam seus agendamentos manualmente.

Este é o **MVP (Minimum Viable Product)** do sistema, com uma base sólida para evoluir futuramente para uma aplicação web.

---

## ✨ Funcionalidades

- ✔️ Cadastro de clientes
- ✔️ Listagem de clientes (com histórico de agendamentos e valores)
- ✔️ Visualização de serviços disponíveis, organizados por categoria
- ✔️ Agendamento de horários, com suporte a múltiplos serviços no mesmo atendimento
- ✔️ Validação para evitar agendamentos duplicados no mesmo horário
- ✔️ Cancelamento de agendamentos
- ✔️ Persistência de dados no SQL Server via JDBC

---

## 🛠️ Tecnologias utilizadas

- **Java 21**
- **JDBC** (conexão com banco de dados)
- **SQL Server** (SQLEXPRESS)
- **Maven** (gerenciamento de dependências)
- **Padrão DAO** (separação entre lógica de negócio e acesso a dados)
- Programação Orientada a Objetos (POO)

---

## 📂 Estrutura do projeto

```
src/main/java/com/agendamento/
├── Main.java                    # Ponto de entrada e menu interativo do sistema
├── Conexao.java                 # Gerenciamento da conexão com o banco de dados
├── Cliente.java                 # Entidade Cliente
├── ClienteDAO.java              # Operações de banco de dados para Cliente
├── Servico.java                 # Entidade Serviço
├── ServicoDAO.java              # Operações de banco de dados para Serviço
├── Agendamento.java             # Entidade Agendamento
├── AgendamentoDAO.java          # Operações de banco de dados para Agendamento
└── AgendamentoDetalhado.java    # DTO para exibição de agendamentos com dados do serviço
database-schema.sql              # Script de criação das tabelas do banco
```

---

## ⚙️ Como executar o projeto

### Pré-requisitos

- JDK 21 ou superior
- Maven
- SQL Server (Express ou superior) com o serviço **TCP/IP habilitado**
- Driver JDBC do SQL Server (já configurado via Maven)

### 1. Clone o repositório

```bash
git clone https://github.com/gabriel-oliveira05/Sistema-Agendamento-Java.git
cd Sistema-Agendamento-Java
```

### 2. Crie o banco de dados

Execute o script `database-schema.sql` no seu SQL Server para criar as tabelas necessárias.

### 3. Configure a variável de ambiente com a senha do banco

Por segurança, a senha de conexão não fica no código-fonte. Defina a variável de ambiente `DB_PASSWORD` com a senha do usuário do banco antes de rodar a aplicação.

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD="sua_senha_aqui"
```

**Linux/macOS:**
```bash
export DB_PASSWORD="sua_senha_aqui"
```

### 4. Rode a aplicação

```bash
mvn compile exec:java -Dexec.mainClass="com.agendamento.Main"
```

---

## 🖥️ Demonstração

O sistema roda via terminal com um menu interativo:

```
=================================
|    SISTEMA DE AGENDAMENTO     |
=================================
[1]- Cadastrar Cliente
[2]- Listar Clientes
[3]- Ver Serviços Disponíveis
[4]- Agendar Horário
[5]- Cancelar Agendamento
[0]- Sair
=================================
```

---

## 🚀 Próximos passos

- [ ] Migrar para uma aplicação web com HTML5, CSS3 e JavaScript
- [ ] Adicionar autenticação de usuários
- [ ] Implementar edição de clientes e serviços
- [ ] Criar testes automatizados

---

## 👤 Autor

**Gabriel Oliveira**
[LinkedIn](https://www.linkedin.com/in/gabriel-oliveira-927251362) · [GitHub](https://github.com/gabriel-oliveira05)

---

Feedbacks e sugestões são muito bem-vindos! Sinta-se à vontade para abrir uma *issue* ou enviar um *pull request*.
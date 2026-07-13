-- SQL Server database schema for agendamento-terminal

CREATE TABLE Clientes (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nome NVARCHAR(100) NOT NULL,
    telefone NVARCHAR(50) NOT NULL,
    email NVARCHAR(150) NOT NULL
);

CREATE TABLE Servicos (
    id INT IDENTITY(1,1) PRIMARY KEY,
    nome NVARCHAR(100) NOT NULL,
    preco DECIMAL(10,2) NOT NULL
);

CREATE TABLE Agendamentos (
    id INT IDENTITY(1,1) PRIMARY KEY,
    cliente_id INT NOT NULL REFERENCES Clientes(id),
    servico_id INT NOT NULL REFERENCES Servicos(id),
    data_hora DATETIME2 NOT NULL
);

# TrabalhoFinalES

## Descrição

TrabalhoFinalES é um sistema de gerenciamento de biblioteca desenvolvido em Java utilizando JPA (Hibernate) para persistência de dados e uma interface gráfica com Swing. O projeto permite o cadastro de alunos e livros, realização de empréstimos e devoluções, além de consultas e relatórios.

Este projeto foi desenvolvido como trabalho final da disciplina de Engenharia de Software.

## Funcionalidades

- **Cadastro de Alunos**: Permite registrar novos alunos no sistema.
- **Cadastro de Livros**: Permite registrar novos livros, incluindo títulos e itens físicos.
- **Empréstimo de Livros**: Realiza empréstimos de livros para alunos, verificando disponibilidade.
- **Devolução de Livros**: Processa a devolução de livros emprestados, calculando possíveis débitos por atraso.
- **Consultas e Relatórios**: Oferece consultas sobre alunos, livros, empréstimos e débitos.

## Tecnologias Utilizadas

- **Java 11**: Linguagem de programação principal.
- **Maven**: Gerenciamento de dependências e build.
- **JPA/Hibernate**: ORM para persistência de dados.
- **MySQL**: Banco de dados relacional.
- **Swing**: Interface gráfica do usuário.
- **Logback**: Framework de logging.
- **JUnit 5**: Para testes unitários.

## Pré-requisitos

- JDK 11 ou superior instalado.
- MySQL Server instalado e em execução.
- Maven instalado (opcional, pois o projeto inclui wrapper Maven).

## Instalação

1. **Clone o repositório**:
   ```
   git clone <url-do-repositorio>
   cd TrabalhoFinalES
   ```

2. **Configure o banco de dados**:
   - Crie um banco de dados MySQL chamado `biblioteca_db`.
   - Execute o script `src/main/resources/schema.sql` para criar as tabelas.
   - Atualize as configurações de conexão no arquivo `src/main/java/com/mycompany/trabalhofinales/resources/database.properties` se necessário.

3. **Compile o projeto**:
   ```
   mvn clean compile
   ```

4. **Execute o projeto**:
   ```
   mvn exec:java -Dexec.mainClass="com.mycompany.trabalhofinales.Main"
   ```

## Uso

Após executar o projeto, a interface gráfica será aberta. Navegue pelas opções do menu principal para:

- Cadastrar alunos e livros.
- Realizar empréstimos e devoluções.
- Consultar informações do sistema.

## Estrutura do Projeto

```
src/
├── main/
│   ├── java/
│   │   └── com/mycompany/trabalhofinales/
│   │       ├── Main.java                    # Classe principal
│   │       ├── controller/                  # Controladores da aplicação
│   │       ├── dao/                         # Data Access Objects
│   │       ├── model/                       # Modelos de dados
│   │       ├── resources/                   # Arquivos de configuração
│   │       ├── service/                     # Serviços de negócio
│   │       ├── util/                        # Utilitários
│   │       └── view/                        # Interfaces gráficas
│   └── resources/
│       ├── schema.sql                      # Script de criação do banco
│       └── META-INF/
│           └── persistence.xml             # Configuração JPA
└── test/
    └── java/                               # Testes unitários
```

## Contribuição

Contribuições são bem-vindas! Para contribuir:

1. Faça um fork do projeto.
2. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`).
3. Commit suas mudanças (`git commit -am 'Adiciona nova feature'`).
4. Push para a branch (`git push origin feature/nova-feature`).
5. Abra um Pull Request.

## Licença

Este projeto é distribuído sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.
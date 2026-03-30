#  TaskManager API - Sistema de Gestão de Tarefas Corporativas

API REST robusta desenvolvida para gerenciamento de produtividade em ambientes corporativos, com foco em segurança de dados, auditoria de tarefas e regras de visibilidade hierárquica.

---

##  Tecnologias e Ferramentas
* **Linguagem:** Java 25
* **Framework:** Spring Boot 4.0
* **Segurança:** Spring Security + JWT (JSON Web Tokens) + BCrypt
* **Banco de Dados:** PostgreSQL
* **Migrações:** Flyway
* **Testes:** JUnit 5 + Mockito (Testes de Unidade)
* **Documentação:** Swagger / OpenAPI 3.0
* **Gerenciador de Dependências:** Maven

![img_2.png](img_2.png)
---

##  Diferenciais Técnicos e Regras de Negócio
Este projeto não é um "CRUD simples". Ele implementa padrões de engenharia utilizados em sistemas bancários:

1. **Muro de Visibilidade (Hierarquia):** - Gestores (`BOSS`) visualizam todas as tarefas do departamento.
    - Funcionários (`EMPLOYEE`) possuem visão restrita, acessando apenas tarefas atribuídas a eles.
2. **Auditoria de Conclusão:** Para marcar uma tarefa como concluída, o sistema exige obrigatoriamente um relatório técnico, armazenado em tabela de auditoria vinculada.
3. **Segurança Stateless:** Autenticação via tokens JWT, garantindo que a API não armazene estado no servidor (escalabilidade).
4. **Alertas Proativos:** Lógica de busca otimizada para identificar tarefas vencendo no dia atual e permitir priorização imediata (`isPinned`).
5. **Tratamento de Erros Global:** Implementação de um `@RestControllerAdvice` para garantir que a API nunca exponha detalhes internos (Stack Traces) ao usuário final.

---

##  Como rodar o projeto
1. Clone o repositório.
2. Configure o PostgreSQL no seu `application.properties`.
3. Execute `mvn clean install` para baixar as dependências.
4. Execute a classe `ApiApplication`.
5. Acesse a documentação interativa em: `http://localhost:8081/swagger-ui.html`

##  Testes
Para rodar a suíte de testes de unidade e garantir a integridade das regras de negócio:
```bash
mvn test

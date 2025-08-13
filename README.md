# Sistema de Solicitação e Emissão de Apólices de Seguro

Este projeto implementa um serviço de solicitação de apólices de seguro, processando integrações 
com APIs externas de fraude, eventos de pagamento e autorização de subscrição, utilizando mensageria com RabbitMQ.


## 📌 Detalhes da solução

Inicialmente, é possível cadastrar uma apólice passando os dados solicitados. Assim que esses dados são recebidos,
é criado uma apólice no banco de dados, com o status "RECEIVED". Após esse passo, a apólice é enviada a API de fraude
para avaliação do tipo de cliente. Dependendo dessa análise, a apólice pode ser validada e alterada para status 
de "PENDING". Caso contrário, será rejeitada e pode ser cancelada.

Se for enviada para o status de "PENDING", ela deverá permanecer nesse status, até que seja cancelada ou a confirmação de pagamento e 
a autorização da subscrição sejam confirmadas. Em caso positivo, a Apólice será alterada 
para status "APPROVED".

Para validar a confirmação de pagamento e a autorização da subscrição, foi criada um mock. Onde é possível bater nos seus
respectivos endpoints, e simular a resposta, de confirmação ou rejeição.

Ao disparar esses endpoints, é enviado para a fila de pagamento e a fila de autorização da subscrição. A resposta será lida
pelo consumidor, e as regras de aprovada ou não, serão validadas. Caso ambas sejam confirmadas, a apólice será aprovada.

Durante todo o trajeto, as mudanças de status são notificadas por meio de mensagens, enviadas para o RabbitMQ. 
Nesse momento, assumi a premissa que, os outros serviços que não deveriam ser desenvolvidos iriam processar essas mensagens.
E então eu criei o mock de pagamento e autorização da subscrição simulando as respostas deles para o meu serviço, conforme dito anteriormente.

## ⚙️ Requisitos

- Java 17+
- Docker

## ▶️ Como testar

- Clone esse repositório
- Na pasta raiz desse projeto, você pode subir o arquivo "docker-compose.yml" com o comando "docker-compose up". Será o responsável por subir o banco de dados e o rabbitMq.
- Rode a aplicação rodando a classe "ApoliceApplication", na pasta "src/main/java"
- Na pasta "docs", existe um arquivo chamado "Insomnia.json", que pode ser importado no Insomnia para testar as rotas

O exemplo padrão utilizado na "request" para criar apólice foi o mesmo que está no documento pdf enviado nesse desafio. 
Se aplica tambem a API de fraude, que está retornando o mesmo exemplo de "response", contido no pdf. 
- Caso seja necessário alterar a resposta da API de fraude, pode modificar no método "getFraudCheck" em "FraudController"

Nesse mesmo arquivo do Insomnia, você vai encontrar as rotas para pagamento, onde pode ser passado o ID da apolice e o status de "CONFIRMED" ou "REJECTED" 
Além da rota para autorização da subscrição, passando ID da apolice e o status de "AUTHORIZED" ou "DENIED"

Por fim você pode listar apolice pelo ID e listar pelo número do ID do customer. Além de cancelar a apólice 
se atender os requisitos.


## 🧪 Testes

Este projeto possui testes unitários e de integração para garantir a qualidade do código. Com foco nos testes
para validação de classificação dos clientes.

Com o projeto rodando, basta executar o comando "./gradlew test" no terminal, na pasta raiz do projeto.
Ou se preferir, basta rodar a classe ApliceApplicationTests.java, na pasta "src/test/java", na IDE de sua preferência.

A cobertura dos testes pode ser visualizada no arquivo "build/reports/jacoco/test/html/index.html"

## 📈 Observabilidade

O projeto conta com Spring Boot Actuator para realizar o monitoramento

Na pasta "docs", no "Insomnia.json", existe uma collection chamada "Health" 
para monitorar o status do projeto.

Além dos logs na aplicação para acompanhamento do fluxo.














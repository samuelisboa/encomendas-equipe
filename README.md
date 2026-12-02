# encomendas-uniesp

API para o Desafio em Equipe: controle de encomendas personalizadas. Ver [PROPOSTA.md](PROPOSTA.md).

Requer Java 21.

    ./mvnw spring-boot:run     # perfil local, banco H2 em memória (dados somem ao parar)
    ./mvnw test

Exemplos de chamadas em `http/encomendas.http`.

Limitações: sem autenticação; duas confirmações simultâneas podem ultrapassar a capacidade do dia.

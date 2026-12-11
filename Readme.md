## Requisitos funcionais

1. Conectar pelo menos dois clientes ao mesmo servidor TCP, atendidos por threads independentes.
2. Receber os dados pelo menu do cliente e enviá-los ao servidor. Cliente: Carlos; Peso: 3; Modalidade: EXPRESSO.

Validar e processar no servidor. Peso maior que zero e até 30 kg; NORMAL R$ 5/kg, EXPRESSO R$ 10/kg.
3. Persistir o registro válido no MySQL e retornar o ID e o resultado ao cliente.
4. Consultar pelo ID a partir de qualquer cliente.
5. Tratar erros sem encerrar o servidor: Peso 40 kg ou modalidade inválida; ID inexistente e entradas incompatíveis.
## Arquitetura e ambiente

Java 21, Eclipse, sockets TCP (porta sugerida 5000), threads, exceptions, collections, bibliotecas JAR manuais, JPA/Hibernate e MySQL 5.7. Execute um servidor e duas instâncias do cliente, inclusive no mesmo computador. Somente o servidor acessa o banco e executa as regras. O cliente apresenta menus e envia solicitações. O protocolo é livre. Não utilizar Maven, Spring Boot, JPQL ou exigir dirty checking. Não é necessário interface gráfica, autenticação ou relacionamentos.

# Exemplos de console
IDs e mensagens são ilustrativos. Conecte ambos os clientes antes das operações.

Cliente 1
===== CÁLCULO DE FRETES =====
Conectado ao servidor!
1 - Calcular frete
2 - Consultar cotação
0 - Desconectar
Escolha: 1
Cliente: Carlos
Peso: 3
Modalidade: EXPRESSO
Registro efetuado. ID: 15
R$ 30,00

1 - Calcular frete
2 - Consultar cotação
0 - Desconectar
Escolha:
Cliente 2
===== CÁLCULO DE FRETES =====
Conectado ao servidor!
1 - Calcular frete
2 - Consultar cotação
0 - Desconectar
Escolha: 2
Informe o ID: 15
Cliente: Carlos
Peso: 3
Modalidade: EXPRESSO
R$ 30,00

1 - Calcular frete
2 - Consultar cotação
0 - Desconectar
Escolha: 2
Informe o ID: 999
ERRO: Registro não encontrado.

1 - Calcular frete
2 - Consultar cotação
0 - Desconectar
Escolha:

Servidor
Servidor iniciado na porta 5000.
Cliente 1 conectado.
Cliente 2 conectado.
Registro 15 persistido.
Cliente 2 consultou registro 15.
Registro 999 não encontrado.
Servidor continua aguardando solicitações.
Banco de dados
Host: edumysql.acesso.rj.senac.br; porta: 3306; banco: avaliacao_programacao_ii; credenciais fornecidas pelo professor. Tabela: q13_fretes. Já criada; não executar DDL.

Campo Tipo
id BIGINT, PK, AUTO_INCREMENT
cliente VARCHAR(100)
peso DOUBLE
modalidade VARCHAR(20)
valor DECIMAL(10,2)
Dicas
ServerSocket, Socket, BufferedReader, PrintWriter, Scanner, Thread ou Runnable. Use uma coleção para mapa de modalidades e tarifas; se for histórico da sessão, exiba seus registros ao usuário. Crie FreteInvalidoException e trate também erros de conversão e comunicação. Use @Entity, @Table(name="q13_fretes"), @Id e @GeneratedValue(strategy=GenerationType.IDENTITY). Utilize persist() e find(). Uma EntityManagerFactory compartilhada e um EntityManager por thread, fechado ao terminar. Transações com commit e rollback. Configure src/META-INF/persistence.xml com hibernate.hbm2ddl.auto=validate. Inclua os JARs no Classpath. Não implemente funcionalidades além das solicitadas.
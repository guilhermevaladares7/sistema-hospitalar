# Sistema de Informação Hospitalar (SIH)

Trabalho prático de **Programação Modular** — Engenharia de Software, PUC Minas.

Sistema para gerenciar pacientes, profissionais da saúde, consultas, atendimentos de emergência, procedimentos cirúrgicos, internações, quartos e o histórico médico dos pacientes de um hospital. Desenvolvido em Java com Spring Boot e arquitetura em camadas.

## Integrantes

- Guilherme Ferreira Valadares
- Vinicius Eduardo de Souza Matos Silva

## Tecnologias

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- MySQL (banco de dados da aplicação)
- H2 (banco em memória, usado nos testes e no perfil `h2`)
- JUnit 5

## Como rodar

Pré-requisitos: **JDK 21** e **MySQL 8**. Não precisa instalar o Maven, porque o projeto usa o Maven Wrapper (`mvnw`).

### Com MySQL

O banco `sih` é criado automaticamente na primeira execução, em `localhost:3306`. O usuário e a senha vêm das variáveis de ambiente `DB_USER` e `DB_PASSWORD`. Se elas não existirem, o padrão é `root` e `root`.

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="sua_senha"
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS, use `./mvnw spring-boot:run`.

### Sem MySQL (perfil h2)

Para testar rapidamente, sem instalar nada além do JDK. Os dados ficam em memória e somem ao fechar a aplicação.

```bash
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```

A aplicação sobe em [http://localhost:8080](http://localhost:8080).

### Testes

```bash
.\mvnw.cmd test
```

Os testes usam o H2 em memória e não precisam do MySQL.

## Arquitetura

```
src/main/java/br/pucminas/sih
├── controller     endpoints REST
├── service        coordena cada operação dentro de uma transação
├── repository     acesso ao banco com Spring Data JPA
├── model          classes de domínio e regras de negócio
├── dto            formato do JSON de entrada (Request) e de saída (Response)
├── filtro         interfaces funcionais de critério, classificação e ordenação
├── exception      exceções e tratamento global de erros
└── config         carga de dados de exemplo no perfil h2 (CommandLineRunner)
src/main/resources
├── static                       telas do front-end integradas à API (js/ com um script por tela)
├── application.properties       configuração do MySQL
└── application-h2.properties    configuração do perfil h2
src/test                         testes de domínio, repositórios, serviços e validação
docs
├── SPRINT2_TPPM.pdf             enunciado da Sprint 2
├── SPRINT3_TPPM.pdf             enunciado da Sprint 3
├── api/requisicoes.http         exemplos de todas as requisições (REST Client)
├── diagrama-de-classes
└── cartoes-crc
```

Uma requisição segue o caminho `controller → service → model → repository`. As **regras de negócio ficam no `model`**: os services só buscam os objetos, chamam os métodos de domínio e controlam a transação com `@Transactional`. Os services devolvem DTOs, nunca as entidades JPA.

## Modelo de domínio

### Profissionais da saúde

`ProfissionalSaude` é abstrata e herda de `Pessoa` (nome, telefone e e-mail). Todo profissional tem registro profissional e horários de disponibilidade. Persistência com `SINGLE_TABLE`, usando a coluna `categoria`.

| Categoria | O que faz |
|---|---|
| `ClinicoGeral` | Realiza consultas de rotina e pode encaminhar pacientes para uma especialidade |
| `Especialista` | Tem uma `Especialidade` e realiza consultas especializadas da sua área |
| `Cirurgiao` | Tem uma `AreaCirurgica` e realiza procedimentos cirúrgicos, que ficam registrados na sua lista |

As diferenças entre as categorias são feitas por polimorfismo: métodos como `realizaConsultaDeRotina()`, `atuaEm(especialidade)`, `podeEncaminhar()` e `realizaProcedimentoCirurgico()` são sobrescritos em cada subclasse.

### Modalidades de atendimento

`Atendimento` é abstrata e guarda o que é comum a todas as modalidades (paciente, profissional e observações). Cada modalidade implementa o próprio **`validarRealizacao()`**, com as condições necessárias pra ser realizada.

| Modalidade | Validação própria |
|---|---|
| `ConsultaRotina` | O profissional precisa ser clínico geral, atender nesse dia e horário e não ter outra consulta no mesmo horário |
| `ConsultaEspecializada` | O profissional precisa ser especialista da mesma especialidade da consulta, com a mesma checagem de agenda |
| `AtendimentoEmergencia` | Não depende de agenda. Só pode ser iniciado se estiver aguardando avaliação |
| `ProcedimentoCirurgico` | O profissional precisa ser cirurgião habilitado na área do procedimento, e nem o cirurgião, nem a sala cirúrgica, nem o paciente podem estar ocupados no período previsto |
| `Internacao` | O paciente não pode ter outra internação ativa, e o quarto precisa ter vaga e aceitar acompanhante, se pedido |

`ConsultaRotina` e `ConsultaEspecializada` herdam de `Consulta` (data, horário, motivo e situação), persistidas em `SINGLE_TABLE` com a coluna `modalidade`.

### Situações e transições

Todas as situações são enums persistidos pelo nome (`@Enumerated(EnumType.STRING)`), nunca como texto livre. As transições permitidas ficam dentro do próprio enum (`podeMudarPara` e `validarMudancaPara`), e qualquer mudança inválida lança `RegraNegocioException`.

**Consulta (`SituacaoConsulta`)**

| De | Pode ir para |
|---|---|
| AGENDADA | CONFIRMADA, CANCELADA, NAO_COMPARECEU |
| CONFIRMADA | EM_ATENDIMENTO, CANCELADA, NAO_COMPARECEU |
| EM_ATENDIMENTO | CONCLUIDA |
| CONCLUIDA, CANCELADA, NAO_COMPARECEU | situações finais (reagendar cria uma consulta nova) |

**Emergência (`SituacaoEmergencia`):** AGUARDANDO_AVALIACAO → EM_ATENDIMENTO → CONCLUIDO. A prioridade (`BAIXA`, `MODERADA`, `ALTA`, `CRITICA`) define a ordem da fila: primeiro a mais urgente e, em caso de empate, quem chegou antes.

**Procedimento cirúrgico (`SituacaoProcedimento`):** AGENDADO → EM_ANDAMENTO → CONCLUIDO, ou AGENDADO → CANCELADO. Não é possível concluir sem ter iniciado. O início e o fim registram a data e hora efetivas.

### Encaminhamento

Criado por `ProfissionalSaude.encaminhar(...)`. Só um clínico geral pode encaminhar, a partir de uma consulta de rotina **dele** que esteja **concluída**. Guarda o paciente, o clínico, a consulta de origem, a especialidade de destino, o motivo e a data.

### Tipos de quarto e cálculo da diária

`Quarto` é abstrato (`SINGLE_TABLE`, coluna `tipo`). Atributos comuns: número, andar, valor base da diária, ar-condicionado, banheiro privativo e situação. Cada tipo define a capacidade, se aceita acompanhante e como calcula a diária.

| Tipo | Capacidade | Acompanhante | Diária |
|---|---|---|---|
| `Enfermaria` | número de leitos | não | valor base com 5% de desconto por leito além do primeiro, até 20% |
| `Apartamento` | 1 paciente | só se tiver leito de acompanhante | valor base + adicional do leito (padrão R$ 40, elétrico R$ 90) + R$ 80 se tiver acompanhante |
| `Uti` | número de leitos | não | valor base + 50%, e + 20% se tiver isolamento |

A situação do quarto (`DISPONIVEL` ou `OCUPADO`) é atualizada automaticamente ao ocupar ou liberar uma vaga. O valor total da internação é a diária vezes os dias cobrados: até a alta prevista enquanto a internação está ativa, e até a alta efetiva depois da alta, com mínimo de 1 diária.

## Regras de negócio

| Regra | Onde está |
|---|---|
| CPF, registro profissional e número do quarto não se repetem | services (`existsBy...`) e colunas `UNIQUE` no banco |
| Consulta de rotina só com clínico geral | `ConsultaRotina.validarRealizacao()` |
| Consulta especializada só com especialista da mesma área | `ConsultaEspecializada.validarRealizacao()` e `Especialista.atuaEm()` |
| Profissional sem dois atendimentos no mesmo horário | `Consulta.validarHorarioNaAgenda()` e `ProfissionalSaude.possuiOutraConsultaNoHorario()` |
| Paciente sem dois atendimentos simultâneos | `Paciente.possuiOutroAtendimentoNoPeriodo()` e `Atendimento.ocupaPeriodo()` |
| Sala cirúrgica sem duas reservas no mesmo período | `SalaCirurgica.reservar()` e `SalaCirurgica.possuiOutraReservaNoPeriodo()` |
| Procedimento só com cirurgião habilitado na área | `Cirurgiao.habilitadoPara()` |
| Consulta só dentro da disponibilidade do profissional | `Disponibilidade.contem()` e `ProfissionalSaude.atendeNoHorario()` |
| Transições de situação da consulta | `SituacaoConsulta.podeMudarPara()` |
| Fila de emergência por prioridade e chegada | `AtendimentoEmergencia.ORDEM_DE_ATENDIMENTO` |
| Procedimento não conclui sem iniciar | `SituacaoProcedimento.podeMudarPara()` |
| Procedimento só com cirurgião e sem conflito de período | `ProcedimentoCirurgico.validarRealizacao()` |
| Encaminhamento só de consulta de rotina concluída do próprio clínico | `ProfissionalSaude.encaminhar()` |
| Internação só com vaga e sem ultrapassar a capacidade | `Quarto.ocupar()`, `Quarto.temVaga()` e `Internacao.validarRealizacao()` |
| Alta libera a vaga e atualiza a situação do quarto | `Internacao.darAlta()` e `Quarto.liberar()` |
| Histórico guarda entrada, saída e quarto da internação | `Internacao.getResumo()` e `HistoricoMedico` |
| Acompanhante só em quarto que permite | `Quarto.validarAcompanhante()` |
| Paciente sem duas internações ativas | `Paciente.adicionarInternacao()` |
| Histórico com todos os atendimentos do paciente | `HistoricoMedico` |

## Sprint 3 — regras, filtros e indicadores

### Agendamento

Toda modalidade sabe o período que ocupa (`Atendimento.ocupaPeriodo(inicio, fim)`): a consulta ocupa 30 minutos a partir do horário, o procedimento ocupa da data prevista até `dataHoraPrevista + duracaoPrevistaMinutos`. Com isso o sistema impede:

- o profissional com dois atendimentos ao mesmo tempo;
- o paciente com dois atendimentos simultâneos (consulta e procedimento, por exemplo);
- a mesma sala cirúrgica reservada duas vezes no mesmo período (`SalaCirurgica`, nova entidade);
- consulta especializada com especialista de outra área, e procedimento com cirurgião de outra área cirúrgica.

### Internação

A internação só é registrada se o quarto tiver vaga. A ocupação nunca passa da capacidade, a alta libera a vaga e devolve o quarto para `DISPONIVEL`, e o histórico do paciente guarda a data de entrada, a data de saída e o quarto.

As observações da internação podem ser informadas no registro, durante a internação (`PATCH /internacoes/{id}/observacoes`) e na alta. Cada nova observação é acrescentada às anteriores, e uma internação finalizada não recebe novas observações.

### Exceções personalizadas

Todas herdam de `RegraNegocioException` e são convertidas pelo `RestExceptionHandler`:

| Exceção | Quando é lançada | Status |
|---|---|---|
| `AtendimentoIndisponivelException` | Profissional, paciente ou sala já ocupados no período, horário fora da agenda ou paciente com internação ativa | 409 |
| `ProfissionalIncompativelException` | Profissional sem a categoria, especialidade ou área cirúrgica exigida | 422 |
| `QuartoSemVagasException` | Internação em quarto sem vagas | 409 |

### Filtros com interfaces funcionais

O pacote `filtro` evita um método por critério. Um filtro é um `Criterio<T>` (interface funcional, com `e`, `ou`, `negar` e `todos` para combinar), uma ordenação é um `Comparator` guardado em um enum e um agrupamento é um `Classificador<T, K>`. A classe `Selecao` aplica tudo com Streams:

| Interface / classe | Papel |
|---|---|
| `Criterio<T>` | Testa se um objeto atende ao filtro, e combina filtros |
| `Classificador<T, K>` | Extrai a chave usada para contar ou agrupar |
| `Selecao` | `filtrar`, `ordenar`, `contar`, `contarPor` e `converter` |
| `CriteriosAtendimento` | `doPaciente`, `doProfissional`, `naSituacao`, `daModalidade`, `naData`, `noPeriodo` |
| `CriteriosQuarto` | `comVaga`, `naSituacao`, `doTipo`, `noAndar`, `aceitaAcompanhante` |
| `OrdenacaoAtendimento` / `OrdenacaoEmergencia` | Ordens disponíveis (mais recentes, paciente, prioridade, chegada...) |

Os services montam o critério com os parâmetros recebidos e chamam um único `listar(Criterio)`, então qualquer combinação de filtros funciona sem métodos novos.

### Indicadores

O `IndicadorService` calcula consultas realizadas em um período, atendimentos por modalidade, quartos disponíveis e ocupados e atendimentos por profissional, todos com `Selecao.contar` e `Selecao.contarPor`.

### Front-end

As telas em `src/main/resources/static` consomem a API com `fetch` (`js/api.js` concentra as chamadas e a formatação). Há telas de dashboard, indicadores, pacientes, profissionais, quartos, todos os atendimentos, consultas (com grade de horários livres), emergências, procedimentos e salas cirúrgicas, internações (com alta) e histórico do paciente. As mensagens de erro das regras de negócio aparecem na própria tela.

## Decisões de projeto

### Por que MySQL

Os dados do sistema são fortemente relacionados: pacientes, profissionais, atendimentos, quartos e salas cirúrgicas se referenciam o tempo todo. Um banco relacional garante:

- **Integridade referencial**: chaves estrangeiras impedem, por exemplo, uma internação apontando para um quarto que não existe.
- **Unicidade**: restrições `UNIQUE` garantem que não existam dois pacientes com o mesmo CPF nem dois profissionais com o mesmo registro profissional.
- **Transações**: o agendamento de consultas e procedimentos e a internação (que ocupa uma vaga do quarto) são gravados de forma atômica; se uma regra falhar no meio da operação, nada fica salvo pela metade.
- **Integração com o Spring Data JPA**: o mapeamento das entidades, a herança e os repositories funcionam diretamente sobre o MySQL, sem código de acesso a dados escrito à mão.

O H2 é usado apenas nos testes automatizados (em memória, recriado a cada execução) e no perfil `h2` de demonstração, para rodar o sistema sem precisar instalar o MySQL.

### Por que as exceções personalizadas estendem `RuntimeException`

`AtendimentoIndisponivelException`, `ProfissionalIncompativelException` e `QuartoSemVagasException` estendem `RegraNegocioException`, que estende `RuntimeException`:

- **Rollback automático**: o `@Transactional` do Spring desfaz a transação quando uma exceção não verificada é lançada, então uma regra violada no meio do agendamento ou da internação não deixa dados inconsistentes no banco.
- **Tratamento centralizado**: as exceções atravessam service e controller sem `throws` nem `try/catch` espalhados e são convertidas em resposta HTTP (409 ou 422) num único lugar, o `RestExceptionHandler`.
- **Natureza do erro**: são violações de regra de negócio que o cliente corrige mudando a requisição (outro horário, outro quarto, outro profissional), e não falhas de infraestrutura das quais o código precise se recuperar.

### Edição de cadastros sem exclusão

Pacientes e profissionais podem ter nome, contato e (no caso do paciente) data de nascimento e endereço atualizados por `PUT`. CPF, registro profissional, categoria e especialidade ficam fixos, porque identificam a pessoa e garantem a compatibilidade dos atendimentos já registrados.

Não há exclusão de pacientes, profissionais ou quartos: eles são referenciados por consultas, internações e procedimentos, e apagá-los quebraria o histórico médico que o sistema precisa manter.

### Alteração de estado por métodos do domínio

As entidades não expõem setters públicos. Toda mudança de estado que envolve regra de negócio passa por um método com nome do domínio, que valida antes de alterar o atributo:

- `Pessoa.atualizarContato` e `Paciente.atualizarDados` não aceitam nome, telefone ou e-mail em branco, data de nascimento no futuro nem paciente sem endereço.
- `Especialista.alterarEspecialidade` e `Cirurgiao.alterarAreaCirurgica` não deixam o profissional sem área de atuação.
- `Internacao.alterarDataPrevistaAlta` não aceita alta prevista antes da entrada.

Assim os getters apenas retornam valores, a validação fica concentrada nos métodos do domínio e nenhuma parte do sistema consegue colocar um objeto em estado inválido contornando essas regras.

### Interfaces funcionais `Criterio` e `Classificador`

`Criterio<T>` e `Classificador<T, K>` são interfaces funcionais do próprio domínio, equivalentes a `Predicate<T>` e `Function<T, K>` do Java. Foram criadas com nomes em português para deixar as regras de filtro legíveis (`criterio.atende(consulta)`, `classificador.classificar(atendimento)`).

- `Criterio` permite compor filtros com `e`, `ou` e `negar`, combinando critérios simples em vez de escrever um método para cada combinação de filtros.
- `Classificador` agrupa e converte itens, usado nos indicadores (`Selecao.contarPor`) e na conversão para os DTOs (`Selecao.converter`).
- `Selecao` concentra as operações genéricas de filtrar, ordenar e contar, reaproveitadas pelos services de listagem e de indicadores.

## Tratamento de erros

O `RestExceptionHandler` (`@RestControllerAdvice`) converte as exceções em respostas JSON com status, mensagem e detalhes:

| Situação | Status |
|---|---|
| Regra de negócio violada (`RegraNegocioException`) | 400 |
| Atendimento indisponível ou quarto sem vagas | 409 |
| Profissional incompatível | 422 |
| Dados inválidos na requisição (Bean Validation) | 400 |
| JSON mal formatado ou parâmetro inválido | 400 |
| Recurso não encontrado (`RecursoNaoEncontradoException`) | 404 |
| Violação de restrição do banco | 409 |

## Endpoints

A API usa POST para criar (responde `201 Created` com o cabeçalho `Location`), GET para listar e buscar, e PATCH para as mudanças de situação (confirmar, iniciar, concluir, cancelar, dar alta etc.). Há exemplos prontos de todas as requisições, incluindo casos de erro, em [`docs/api/requisicoes.http`](docs/api/requisicoes.http) (extensão REST Client do VS Code).

### Pacientes

| Método | Rota | Descrição |
|---|---|---|
| POST | `/pacientes` | Cadastra um paciente |
| GET | `/pacientes` | Lista os pacientes |
| GET | `/pacientes?cpf=000.000.000-00` | Busca por CPF |
| GET | `/pacientes/{id}` | Busca por id |
| PUT | `/pacientes/{id}` | Atualiza nome, data de nascimento, contato e endereço (o CPF não muda) |
| GET | `/pacientes/{id}/historico` | Histórico de atendimentos e encaminhamentos |
| GET | `/pacientes/{id}/atendimentos` | Todos os atendimentos do paciente, do mais recente ao mais antigo |

### Profissionais

| Método | Rota | Descrição |
|---|---|---|
| POST | `/profissionais/clinicos-gerais` | Cadastra um clínico geral |
| POST | `/profissionais/especialistas` | Cadastra um especialista |
| POST | `/profissionais/cirurgioes` | Cadastra um cirurgião |
| GET | `/profissionais` | Lista todos |
| GET | `/profissionais?especialidade=CARDIOLOGIA` | Lista especialistas de uma área |
| GET | `/profissionais?especialidade=CARDIOLOGIA&data=2026-11-11&horario=10:00` | Especialistas disponíveis nesse dia e horário |
| GET | `/profissionais/{id}` | Busca por id |
| PUT | `/profissionais/{id}` | Atualiza nome, telefone e e-mail (registro, categoria e especialidade não mudam) |

### Consultas

| Método | Rota | Descrição |
|---|---|---|
| POST | `/consultas/rotina` | Agenda uma consulta de rotina |
| POST | `/consultas/especializada` | Agenda uma consulta especializada |
| GET | `/consultas` | Lista as consultas |
| GET | `/consultas?data=2026-11-11&profissionalId=1&pacienteId=1&situacao=AGENDADA` | Filtros combináveis por data, profissional, paciente e situação |
| GET | `/consultas/{id}` | Busca por id |
| PATCH | `/consultas/{id}/confirmar` | Confirma |
| PATCH | `/consultas/{id}/iniciar` | Inicia o atendimento |
| PATCH | `/consultas/{id}/concluir` | Conclui (com observações) |
| PATCH | `/consultas/{id}/cancelar` | Cancela |
| PATCH | `/consultas/{id}/nao-compareceu` | Registra não comparecimento |
| POST | `/consultas/{id}/encaminhamentos` | Encaminha a partir de uma consulta de rotina concluída |

### Emergências

| Método | Rota | Descrição |
|---|---|---|
| POST | `/emergencias` | Abre um atendimento de emergência |
| GET | `/emergencias?aguardando=true` | Fila de espera ordenada por prioridade e chegada |
| GET | `/emergencias?situacao=EM_ATENDIMENTO&ordem=CHEGADA` | Lista por situação, ordenada por `PRIORIDADE` (padrão), `CHEGADA` ou `PACIENTE` |
| GET | `/emergencias/{id}` | Busca por id |
| PATCH | `/emergencias/{id}/iniciar` | Inicia o atendimento |
| PATCH | `/emergencias/{id}/concluir` | Conclui (com observações) |

### Procedimentos cirúrgicos

| Método | Rota | Descrição |
|---|---|---|
| POST | `/procedimentos` | Agenda um procedimento |
| GET | `/procedimentos` | Lista os procedimentos |
| GET | `/procedimentos?situacao=AGENDADO` | Lista por situação |
| GET | `/procedimentos?cirurgiaoId={id}` | Procedimentos realizados por um cirurgião |
| GET | `/procedimentos/{id}` | Busca por id |
| PATCH | `/procedimentos/{id}/iniciar` | Inicia (com data e hora de início) |
| PATCH | `/procedimentos/{id}/concluir` | Conclui (com data e hora de fim e observações) |
| PATCH | `/procedimentos/{id}/cancelar` | Cancela |

### Internações

| Método | Rota | Descrição |
|---|---|---|
| POST | `/internacoes` | Registra uma internação |
| GET | `/internacoes` | Lista as internações |
| GET | `/internacoes?ativas=true&pacienteId=1&quartoId=2` | Filtros combináveis: só ativas, por paciente e por quarto |
| GET | `/internacoes/{id}` | Busca por id |
| PATCH | `/internacoes/{id}/alta` | Dá alta (com a data da alta e observações opcionais) |
| PATCH | `/internacoes/{id}/observacoes` | Registra uma observação sobre a evolução do paciente (só em internação ativa) |

### Quartos

| Método | Rota | Descrição |
|---|---|---|
| POST | `/quartos/enfermarias` | Cadastra uma enfermaria |
| POST | `/quartos/apartamentos` | Cadastra um apartamento |
| POST | `/quartos/utis` | Cadastra uma UTI |
| GET | `/quartos` | Lista os quartos |
| GET | `/quartos?disponiveis=true&tipo=ENFERMARIA&andar=2&comAcompanhante=true` | Filtros combináveis: com vaga, tipo, andar e acompanhante |
| GET | `/quartos/{id}` | Busca por id |

### Salas cirúrgicas

| Método | Rota | Descrição |
|---|---|---|
| POST | `/salas-cirurgicas` | Cadastra uma sala |
| GET | `/salas-cirurgicas` | Lista as salas |
| GET | `/salas-cirurgicas?livresEm=2026-11-12T13:30&duracaoMinutos=120` | Salas livres no período |
| GET | `/salas-cirurgicas/{id}` | Busca por id |

### Atendimentos

| Método | Rota | Descrição |
|---|---|---|
| GET | `/atendimentos` | Todas as modalidades juntas |
| GET | `/atendimentos?pacienteId=&profissionalId=&modalidade=&situacao=&inicio=&fim=&ordem=` | Qualquer combinação de filtros; `ordem` aceita `MAIS_RECENTES`, `MAIS_ANTIGOS`, `PACIENTE`, `PROFISSIONAL` e `MODALIDADE` |

### Indicadores

| Método | Rota | Descrição |
|---|---|---|
| GET | `/indicadores?inicio=2026-11-01&fim=2026-11-30` | Todos os indicadores (sem datas, usa o mês atual) |
| GET | `/indicadores/consultas-realizadas?inicio=&fim=` | Consultas concluídas no período |
| GET | `/indicadores/atendimentos-por-modalidade` | Quantidade por modalidade |
| GET | `/indicadores/quartos` | Quartos disponíveis e ocupados |
| GET | `/indicadores/atendimentos-por-profissional` | Quantidade por profissional |

Ao subir com o perfil `h2`, um `CommandLineRunner` cadastra dados de exemplo quando o banco está vazio (fica desligado nos testes e no MySQL).

## Documentação

- [Enunciado da Sprint 2](docs/SPRINT2_TPPM.pdf)
- [Enunciado da Sprint 3](docs/SPRINT3_TPPM.pdf)
- [Diagrama de classes](docs/diagrama-de-classes/diagrama-classes.png)
- [Cartões CRC](docs/cartoes-crc/Cartões%20CRC.pdf)
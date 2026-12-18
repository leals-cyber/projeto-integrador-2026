# LABSYS — Sistema Interno de Gestão Laboratorial

Aplicação desktop Java 17 + Swing + SQLite + JDBC. Projeto Maven pronto para abrir no IntelliJ IDEA.

## Executar
1. Instale o JDK 17 ou superior e o IntelliJ IDEA.
2. Abra a pasta `LABSYS` pelo IntelliJ como projeto Maven.
3. Aguarde o download das dependências.
4. Execute `br.com.labsys.App`.
5. O banco `labsys.db` será criado automaticamente na pasta do projeto.

## Primeiro acesso
Login: `admin`  
Senha: `admin123`

Altere a senha antes de usar o sistema em ambiente real. Este projeto acadêmico demonstra autenticação básica; para produção, use hash de senha com salt e política de segurança adequada.

## Funcionalidades implementadas
- Login com perfis de recepção, técnico e farmacêutico/biomédico.
- Cadastro e consulta de pacientes.
- Cadastro de amostras com código único.
- Tramitação entre setores ativos.
- Atualização de status com validação do fluxo.
- Consulta de rastreabilidade por código ou CPF.
- Registro de descarte com motivo obrigatório.
- Histórico com usuário e data/hora.
- Persistência real no SQLite.

## Organização
- `model`: entidades e enums.
- `database`: conexão e criação do esquema.
- `repository`: SQL e persistência.
- `service`: regras de negócio.
- `view`: interface Swing.
- `controller`: ponto de entrada da aplicação.

## Observação sobre os diagramas
O DER enviado utiliza nomes de status diferentes do enum do diagrama de classes. Esta implementação adota os estados do diagrama de classes revisado:
`COLETADA`, `EM_PROCESSAMENTO`, `EM_ANALISE`, `CONCLUIDA`, `RESERVA`, `DESCARTADA`.
O fluxo permitido é COLETADA → EM_PROCESSAMENTO → EM_ANALISE → CONCLUIDA, com RESERVA ou DESCARTADA como saídas permitidas a partir das etapas não descartadas. Ajuste essa regra com a equipe/professora caso a versão final do DER seja atualizada.

## Limites
É uma base acadêmica funcional para demonstração. Antes de uso real em laboratório, são necessários testes, revisão de segurança, política de backup, auditoria e validação profissional.

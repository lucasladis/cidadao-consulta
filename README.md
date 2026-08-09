# Cidadão Consulta

Sistema desktop desenvolvido em Java para acompanhamento e gestão de solicitações de consultas/exames encaminhadas por unidades de saúde.

## Status do projeto

🚧 Em desenvolvimento

## Tecnologias utilizadas

- **Java (JDK)** — linguagem de programação
- **Java Swing** — construção da interface gráfica desktop
- **MySQL** — banco de dados relacional
- **JDBC (mysql-connector-j)** — driver de conexão entre a aplicação Java e o MySQL
- **Apache NetBeans** — IDE utilizada no desenvolvimento e gerenciamento do projeto
- **Git e GitHub** — controle de versão e hospedagem do repositório

## Time de desenvolvedores

- Lucas de Oliveira da Costa

## Objetivo do software

O Cidadão Consulta tem como objetivo apoiar unidades de saúde no controle das solicitações de consultas e exames dos cidadãos, permitindo que a equipe (recepção, enfermagem, agentes de saúde e administradores) acompanhe e atualize o andamento de cada guia em tempo real. O sistema busca dar mais transparência ao processo, reduzir a perda de informações sobre o status dos atendimentos e facilitar a comunicação entre os setores envolvidos, do momento da solicitação até a entrega/realização do atendimento.

## Funcionalidades do sistema (requisitos)

- **RF001 – Autenticação de usuários:** tela de login com perfis distintos (Administrador, Enfermeiro, Recepcionista e Agente de Saúde), cada um com permissões e telas específicas.
- **Painel de consultas:** tela inicial com indicadores rápidos e filtros por unidade, status e data, reunindo a listagem geral das consultas.
- **Consulta de status:** busca de uma guia específica com filtros combináveis e linha do tempo exibindo o histórico completo de movimentações.
- **Atualização de status:** alteração do status de uma consulta (Solicitada, Em análise, Autorizada, Em transporte, Entregue ou Cancelada), com registro de observações e definição de quais setores devem ser notificados.
- **Central de notificações:** lista cronológica de alertas gerados automaticamente a cada mudança de status, com destaque para notificações não lidas.
- **Relatórios gerenciais:** filtragem e exportação de dados consolidados por unidade, status e profissional responsável, com indicadores (KPIs) de resumo.
- **Gerenciamento de usuários:** cadastro, edição e definição de permissões de acesso, restrito ao perfil Administrador.
- **Visão simplificada do Agente de Saúde:** interface reduzida com as ações essenciais (avisos, confirmar entrega e histórico) para o acompanhamento domiciliar.
- **Persistência em banco de dados:** todas as informações (usuários, consultas, movimentações e notificações) são armazenadas em um banco MySQL, acessado via JDBC.


# Teste de alteração de commit

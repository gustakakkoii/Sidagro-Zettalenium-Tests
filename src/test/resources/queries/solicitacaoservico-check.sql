select ss.STATUS,
       ss.MUNICIPIO,
       ss.aplicar_aprovacao_tacita,
       ss.PRAZO_APROVACAO_TACITA,
       ss.NOME_SOLICITANTE,
       ss.EMAIL_SOLICITANTE,
       ss.OBSERVACAO
from SOLICITACAO_SERVICO ss
where ss.CPF_SOLICITANTE = ':cpfSolicitante';
select fss.GERA_CERTIFICADO,
       fss.APLICA_APROVACAO_TACITA,
       fss.STATUS
from FORMULARIO_SOLICITACAO_SERVICO fss
where fss.NOME_SERVICO = ':nomeServico';

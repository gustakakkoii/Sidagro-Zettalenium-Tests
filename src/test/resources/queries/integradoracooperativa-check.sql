select ec.CNPJ,
       ec.RAZAO_SOCIAL,
       ec.NOME_FANTASIA,
       ec.TIPO_INTEGRADORA_COOPERATIVA
from INTEGRADORA_COOPERATIVA ec
where ec.CNPJ = ':cnpj';
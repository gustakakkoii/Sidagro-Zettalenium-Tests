select cs.NOME,
       cs.CREDENCIAMENTO,
       cs.STATUS_CERTIFICADORA_SISBOV,
       cs.STATUS,
       pj.CNPJ,
       pj.RAZAO_SOCIAL
from CERTIFICADORA_SISBOV cs
     join PESSOA_JURIDICA pj on pj.ID = cs.PESSOA_JURIDICA_ID
where pj.CNPJ = ':cnpj';
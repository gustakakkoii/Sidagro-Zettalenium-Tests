select pj.NOME_FANTASIA, pj.RAZAO_SOCIAL
from PESSOA_JURIDICA pj
where pj.CNPJ = ':cnpj';
select pep.NOME_PROMOTORA,
       pj.NOME_FANTASIA,
       en.MUNICIPIO,
       en.ESTADO,
       en.ENDERECO,
       en.BAIRRO,
       en.ZONA,
       en.NUMERO
from PROMOTORA_EVENTOS_PECUARIOS pep
     join PESSOA_JURIDICA pj on pj.ID = pep.PESSOA_JURIDICA_ID
     join ENDERECO en on en.ID = pep.ENDERECO_ID
where pj.CNPJ = ':cnpj';
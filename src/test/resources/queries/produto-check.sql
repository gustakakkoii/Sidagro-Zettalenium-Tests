select p.STATUS,
       um.NOME,
       ca.LABEL
from PRODUTO p
     join UNIDADE_MEDIDA um on um.ID = p.UNIDADE_MEDIDA_ID
     join CATEGORIA_AGRO ca on ca.ID = p.CATEGORIA_AGRO_ID
where p.NOME = ':nomeProduto';

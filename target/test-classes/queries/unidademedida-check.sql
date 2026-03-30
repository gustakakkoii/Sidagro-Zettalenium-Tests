select ca.VALUE,
       um.DESCRICAO
from UNIDADE_MEDIDA UM
     join UNIDADE_MEDIDA_CATEGORIA_AGRO umca
        on um.ID = umca.UNIDADE_MEDIDA_ID
     join CATEGORIA_AGRO ca
        on umca.CATEGORIA_AGRO_ID = ca.ID
where um.NOME = ':id';
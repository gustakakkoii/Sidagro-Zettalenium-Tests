delete from UNIDADE_MEDIDA_CATEGORIA_AGRO umca where umca.UNIDADE_MEDIDA_ID IN (
    select um.ID from UNIDADE_MEDIDA um where um.NOME = ':id'
    );
delete from UNIDADE_MEDIDA um where um.NOME = ':id';
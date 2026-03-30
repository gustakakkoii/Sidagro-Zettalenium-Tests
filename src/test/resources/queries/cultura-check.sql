select c.TIPO_CULTURA,
       c.STATUS,
       vc.NOME_VARIEDADE
from CULTURA c
    inner join VARIEDADE_CULTURA vc on c.ID = vc.CULTURA_ID
where c.NOME = ':nomeCultura'
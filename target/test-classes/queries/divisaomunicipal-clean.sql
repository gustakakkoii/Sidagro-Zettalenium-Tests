delete
from ENDERECO_DIVISAO_MUNICIPAL edm
where DIVISAO_MUNICIPAL_ID in (select dm.ID from DIVISAO_MUNICIPAL dm where dm.DIVISAO_MUNICIPAL = ':id');

delete
from ENDERECO e
where DIVISAO_MUNICIPAL_ID in (select dm.ID from DIVISAO_MUNICIPAL dm where dm.DIVISAO_MUNICIPAL = ':id');

delete
from DIVISAO_MUNICIPAL dm
where dm.DIVISAO_MUNICIPAL = ':id';
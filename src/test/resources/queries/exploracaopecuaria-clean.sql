-- Remove os anexos associados às explorações pecuárias da espécie informada
delete
from ANEXO_EXPLORACAO_PECUARIA aep
where aep.EXPLORACAO_PECUARIA_ID in (select ep.ID
                                     from EXPLORACAO_PECUARIA ep
                                          join ESPECIE e on e.ID = ep.ESPECIE_ID
                                     where e.CODIGOMAPA = ':id');

-- Remove os vínculos de pessoas associados às explorações pecuárias da espécie informada
delete
from PESSOA_EXPLORACAO_PECUARIA pep
where pep.EXPLORACAO_PECUARIA_ID in (select ep.ID
                                     from EXPLORACAO_PECUARIA ep
                                          join ESPECIE e on e.ID = ep.ESPECIE_ID
                                     where e.CODIGOMAPA = ':id');

-- Remove as explorações pecuárias vinculadas à espécie informada
delete
from EXPLORACAO_PECUARIA e
where e.ID in (select ep2.ID
                from EXPLORACAO_PECUARIA ep2
                     join ESPECIE e on e.ID = ep2.ESPECIE_ID
                where e.CODIGOMAPA = ':id');

-- Remove os vínculos de exploração pecuária associados às explorações removidas
delete
from VINCULO_EXPLORACAO_PECUARIA vep
where vep.ID in (select ep.VINCULO_EXPLORACAO_PECUARIA_ID
                 from EXPLORACAO_PECUARIA ep
                      join ESPECIE e on e.ID = ep.ESPECIE_ID
                 where e.CODIGOMAPA = ':id');

-- Remove os anexos dos vínculos de exploração pecuária associados à espécie informada
delete
from ANEXO_VINCULO_EXPLORACAO_PECUARIA avep
where avep.ID in (select vep.ANEXO_VINCULO_EXPLORACAO_PECUARIA_ID
                  from VINCULO_EXPLORACAO_PECUARIA vep
                  where vep.ID in (select ep.VINCULO_EXPLORACAO_PECUARIA_ID
                                   from EXPLORACAO_PECUARIA ep
                                        join ESPECIE e on e.ID = ep.ESPECIE_ID
                                   where e.CODIGOMAPA = ':id'));
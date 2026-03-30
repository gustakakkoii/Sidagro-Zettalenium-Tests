-- 1. Remove os Anexos do Profissional (Filho do Profissional)
delete
from ANEXO_PROFISSIONAL
where PROFISSIONAL_ID in (select p.ID
                          from PROFISSIONAL p
                               join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
                               join USUARIO u on pf.USUARIO_ID = u.ID
                          where u.CPF = ':id');

-- 2. Remove o Profissional Area Animal (Especialização)
delete
from PROFISSIONAL_AREA_ANIMAL
where ID in (select p.ID
             from PROFISSIONAL p
                  join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
                  join USUARIO u on pf.USUARIO_ID = u.ID
             where u.CPF = ':id');

-- 3. Remove o Profissional (Pai)
delete
from PROFISSIONAL
where ID in (select p.ID
             from PROFISSIONAL p
                  join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
                  join USUARIO u on pf.USUARIO_ID = u.ID
             where u.CPF = ':id');
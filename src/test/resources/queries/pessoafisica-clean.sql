-- 1. Apaga meios de contato
delete
from MEIO_CONTATO_PESSOA m using PESSOA_FISICA pf,
    USUARIO u
where pf.ID = m.PESSOA_ID
  and u.ID = pf.USUARIO_ID
  and u.CPF = ':id';

-- 2. Apaga anexos de representante legal
delete
from ANEXO_REPRESENTANTE_LEGAL arl using REPRESENTANTE_LEGAL rl, PESSOA_FISICA pf, USUARIO u
where arl.REPRESENTANTE_LEGAL_ID = rl.ID
  and rl.PESSOA_FISICA_ID = pf.ID
  and pf.USUARIO_ID = u.ID
  and u.CPF = ':id';

-- 3. Apaga o representante legal
delete
from REPRESENTANTE_LEGAL rl using PESSOA_FISICA pf, USUARIO u
where rl.PESSOA_FISICA_ID = pf.ID
  and pf.USUARIO_ID = u.ID
  and u.CPF = ':id';

-- 4. Apaga o registro de pessoa_estabelecimento
delete
from PESSOA_ESTABELECIMENTO_AGROPECUARIO pea using PESSOA_FISICA pf, USUARIO u
where pea.PESSOA_ID = pf.ID
  and pf.USUARIO_ID = u.ID
  and u.CPF = ':id';

-- 5. Apaga a pessoa_fisica e captura os IDs
with pessoa_fisica_child as (
    delete
    from PESSOA_FISICA pf using USUARIO u
    where pf.USUARIO_ID = u.ID
        and u.CPF = ':id'
        returning pf.ID
)

-- 6. Apaga a pessoa
delete
from PESSOA
where ID in (select ID from pessoa_fisica_child);

-- 7. Apaga o endereço
delete
from ENDERECO e using USUARIO u
where e.ID in (select ENDERECO_POSTAL_ID
               from PESSOA p
                   join PESSOA_FISICA pf on pf.ID = p.ID
                   join USUARIO u2 on u2.ID = pf.USUARIO_ID
               where u2.CPF = ':id')
  and u.CPF = ':id';

-- 8. Por fim, apaga o usuário
delete
from USUARIO u
where u.CPF = ':id';

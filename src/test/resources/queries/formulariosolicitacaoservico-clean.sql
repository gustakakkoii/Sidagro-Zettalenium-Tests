--Deleta anexos vinculados às solicitações
delete
from ANEXO_SOLICITACAO_SERVICO
where SOLICITACAO_SERVICO_ID in (select ID
                                 from SOLICITACAO_SERVICO
                                 where FORMULARIO_ID in (select ID
                                                         from FORMULARIO_SOLICITACAO_SERVICO
                                                         where NOME_SERVICO = ':id'));

--Deleta documentos vinculados ao formulário
delete
from DOCUMENTO_SOLICITACAO
where FORMULARIO_SOLICITACAO_SERVICO_ID in (select ID
                                            from FORMULARIO_SOLICITACAO_SERVICO
                                            where NOME_SERVICO = ':id');

-- Deleta os logs vinculados à solicitação
delete
from SOLICITACAO_SERVICO_LOG ssl
where ssl.SOLICITACAO_SERVICO_ID in (select ss.ID
                                     from SOLICITACAO_SERVICO ss
                                         join FORMULARIO_SOLICITACAO_SERVICO fsc on fsc.ID = ss.FORMULARIO_ID
                                     where fsc.NOME_SERVICO = ':id');

--Deleta solicitações vinculadas ao formulário
delete
from SOLICITACAO_SERVICO
where FORMULARIO_ID in (select ID
                        from FORMULARIO_SOLICITACAO_SERVICO
                        where NOME_SERVICO = ':id');

--Deleta o formulário
delete
from FORMULARIO_SOLICITACAO_SERVICO
where NOME_SERVICO = ':id';

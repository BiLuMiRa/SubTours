-- Carga inicial demonstrativa para PostgreSQL.
-- Pode ser executada novamente: os codigos de negocio evitam duplicacao.
-- Execute depois que o Hibernate criar/atualizar as tabelas.
-- Usuarios e perfis sao criados por UsuariosIniciais.java com senhas BCrypt.

BEGIN;

-- Cavernas
INSERT INTO caverna
    (nome_caverna, cod_cad_ambiental, municipio, uf, altitude, ultima_insp,
     ind_acesso, extensao, latitude, longitude, datum_geodesico)
VALUES
    ('Caverna da Esperanca', 'PB0001', 'Joao Pessoa', 'PB', 120.00,
     DATE '2025-10-15', TRUE, 350.000, -7.119500, -34.845000, 'SIRGAS2000'),
    ('Gruta do Lajedo', 'PB0002', 'Cabaceiras', 'PB', 390.00,
     DATE '2025-11-10', TRUE, 180.000, -7.488000, -36.286000, 'SIRGAS2000')
ON CONFLICT (cod_cad_ambiental) DO NOTHING;

-- Setores: cada caverna possui um setor de pesquisa.
INSERT INTO setor_pesquisa
    (denominacao, nivel_dificuldade, profuncidade_maxima, extensao, descricao,
     risco_inundacao, condicao_corrente, caverna_id)
SELECT 'Galeria Principal', 'MODERADO', 24.500, 120.000,
       'Trecho principal para levantamento topografico', 'BAIXO', 'EXCELENTE', c.id_caverna
FROM caverna c
WHERE c.cod_cad_ambiental = 'PB0001'
  AND NOT EXISTS (
      SELECT 1 FROM setor_pesquisa s
      WHERE s.caverna_id = c.id_caverna AND s.denominacao = 'Galeria Principal'
  );

INSERT INTO setor_pesquisa
    (denominacao, nivel_dificuldade, profuncidade_maxima, extensao, descricao,
     risco_inundacao, condicao_corrente, caverna_id)
SELECT 'Conduto Leste', 'BAIXO', 12.000, 60.000,
       'Trecho de visita e coleta superficial', 'BAIXO', 'UMIDO_ESCORREGADIO', c.id_caverna
FROM caverna c
WHERE c.cod_cad_ambiental = 'PB0002'
  AND NOT EXISTS (
      SELECT 1 FROM setor_pesquisa s
      WHERE s.caverna_id = c.id_caverna AND s.denominacao = 'Conduto Leste'
  );

-- Pessoas e especializacoes (heranca JOINED).
INSERT INTO pessoa
    (cpf, nome, dt_nasc, email, fone, ativo, logradouro, numero, complemento,
     bairro, cidade, unidade_fed, cep)
VALUES
    ('123.456.789-01', 'Ana Pesquisadora', DATE '1995-04-12', 'ana@subtours.test',
     '83999990001', TRUE, 'Rua das Ciencias', '100', 'Apto 2', 'Centro',
     'Joao Pessoa', 'PB', '58000-000'),
    ('234.567.890-12', 'Bruno Guia', DATE '1988-08-20', 'bruno@subtours.test',
     '83999990002', TRUE, 'Rua da Serra', '25', NULL, 'Centro',
     'Cabaceiras', 'PB', '58480-000')
ON CONFLICT (cpf) DO NOTHING;

INSERT INTO pessoa_pesquisador
    (id_pessoa, registro_inst, area_pesq, titulacao, valor_diario_bolsa)
SELECT p.id_pessoa, 'IFPB-PESQ-001', 'Geologia', 'MESTRADO', 250.00
FROM pessoa p
WHERE p.cpf = '123.456.789-01'
  AND NOT EXISTS (
      SELECT 1 FROM pessoa_pesquisador pp WHERE pp.id_pessoa = p.id_pessoa
  );

INSERT INTO pessoa_guia_espeleologia
    (id_pessoa, num_credenc, nivel_certif, validade_certif, qntd_expedicoes)
SELECT p.id_pessoa, 'GUIA-001', 2, DATE '2028-12-31', 18
FROM pessoa p
WHERE p.cpf = '234.567.890-12'
  AND NOT EXISTS (
      SELECT 1 FROM pessoa_guia_espeleologia g WHERE g.id_pessoa = p.id_pessoa
  );

-- Equipamentos
INSERT INTO equipamento
    (cod_patrimonial, nome, tipo, fabricante, valor, data_compra,
     situ_operacional, exige_calibracao, data_ultima_manuntencao)
VALUES
    ('EQ0001', 'Receptor GPS', 'NAVEGACAO', 'Garmin', 1800.00, DATE '2024-02-10',
     'DISPONIVEL', TRUE, DATE '2025-08-01'),
    ('EQ0002', 'Capacete', 'SEGURANCA', 'Task', 320.00, DATE '2024-05-18',
     'DISPONIVEL', FALSE, DATE '2025-07-01')
ON CONFLICT (cod_patrimonial) DO NOTHING;

-- Documentos associados somente a primeira expedicao.
INSERT INTO plano_seg
    (proceds_evac, ponto_enctr, tempo_sem_comunic, fone_emerg, precisa_med, mapa)
SELECT 'Interromper a atividade, reunir o grupo e retornar pela rota sinalizada.',
       'Entrada da caverna', TIME '00:15', '83999998888', FALSE, NULL
WHERE NOT EXISTS (
    SELECT 1 FROM plano_seg WHERE ponto_enctr = 'Entrada da caverna'
);

INSERT INTO autorizacao_ambiental
    (num_autoriz, orgao_emissor, dt_emissao, validade, situacao, obs, pdf_ass)
SELECT 'A01', 'Orgao Ambiental PB', DATE '2025-11-01', DATE '2027-11-01',
       'ATIVO', 'Documento demonstrativo para testes.', decode('255044462d312e34', 'hex')
WHERE NOT EXISTS (
    SELECT 1 FROM autorizacao_ambiental WHERE num_autoriz = 'A01'
);

INSERT INTO relatorio
    (titulo, resumo, data_submissao, num_paginas, arq_completo,
     situacao_aprovacao, publicacao_aprovada)
SELECT 'Relatorio de reconhecimento', 'Relatorio demonstrativo da expedicao.',
       DATE '2025-10-01', 2, decode('255044462d312e34', 'hex'), 'PENDENTE', FALSE
WHERE NOT EXISTS (
    SELECT 1 FROM relatorio WHERE titulo = 'Relatorio de reconhecimento'
);

-- Expedicao planejada, com documentos, coleta, participacao e uso de equipamento.
INSERT INTO expedicao
    (cod_exped, titulo, objetivo, inicio, termino, orcamento, custo,
     qntd_particps, situacao, canclmnt_emerg, carvena_id, plan_seg_id,
     autoriz_id, relat_id)
SELECT 'EXP20260000001', 'Levantamento inicial', 'Mapear galerias e coletar dados',
       CURRENT_TIMESTAMP + INTERVAL '14 days', CURRENT_TIMESTAMP + INTERVAL '16 days',
       5000.00, 0.00, 2, 'PLANEJADA', FALSE, c.id_caverna,
       ps.id_plan_seg, aa.id_autoriz_amb, r.id_rel
FROM caverna c
CROSS JOIN plano_seg ps
CROSS JOIN autorizacao_ambiental aa
CROSS JOIN relatorio r
WHERE c.cod_cad_ambiental = 'PB0001'
  AND ps.ponto_enctr = 'Entrada da caverna'
  AND aa.num_autoriz = 'A01'
  AND r.titulo = 'Relatorio de reconhecimento'
ON CONFLICT (cod_exped) DO NOTHING;

-- Expedicao autorizada, sem documentos opcionais e sem coleta/utilizacao.
INSERT INTO expedicao
    (cod_exped, titulo, objetivo, inicio, termino, orcamento, custo,
     qntd_particps, situacao, canclmnt_emerg, carvena_id)
SELECT 'EXP20260000002', 'Monitoramento do conduto', 'Monitorar condicoes ambientais',
       CURRENT_TIMESTAMP + INTERVAL '30 days', CURRENT_TIMESTAMP + INTERVAL '32 days',
       3500.00, 500.00, 1, 'AUTORIZADA', FALSE, c.id_caverna
FROM caverna c
WHERE c.cod_cad_ambiental = 'PB0002'
ON CONFLICT (cod_exped) DO NOTHING;

-- Expedicao concluida na mesma caverna da primeira, para filtros com varios resultados.
INSERT INTO expedicao
    (cod_exped, titulo, objetivo, inicio, termino, orcamento, custo,
     qntd_particps, situacao, canclmnt_emerg, carvena_id)
SELECT 'EXP20260000003', 'Reconhecimento concluido', 'Registrar galerias conhecidas',
       TIMESTAMP '2025-06-10 08:00:00', TIMESTAMP '2025-06-10 12:00:00',
       2000.00, 1800.00, 1, 'CONCLUIDA', FALSE, c.id_caverna
FROM caverna c
WHERE c.cod_cad_ambiental = 'PB0001'
ON CONFLICT (cod_exped) DO NOTHING;

-- Participacoes: ha participantes em todas as expedicoes; as duas ultimas ficam sem coletas.
INSERT INTO participacao
    (papel_expedicap, data_confirmacao, valor_diaria, quantidade_dias, presenca,
     observacoes, pessoa_id, exped_id)
SELECT 'PESQUISADOR', CURRENT_DATE, 250.00, 2, FALSE,
       'Participacao demonstrativa', p.id_pessoa, e.id_expedicao
FROM pessoa p CROSS JOIN expedicao e
WHERE p.cpf = '123.456.789-01' AND e.cod_exped = 'EXP20260000001'
ON CONFLICT (pessoa_id, exped_id) DO NOTHING;

INSERT INTO participacao
    (papel_expedicap, data_confirmacao, valor_diaria, quantidade_dias, presenca,
     observacoes, pessoa_id, exped_id)
SELECT 'GUIA', CURRENT_DATE, 300.00, 2, FALSE,
       'Acompanhamento e orientacao do grupo', p.id_pessoa, e.id_expedicao
FROM pessoa p CROSS JOIN expedicao e
WHERE p.cpf = '234.567.890-12' AND e.cod_exped = 'EXP20260000001'
ON CONFLICT (pessoa_id, exped_id) DO NOTHING;

INSERT INTO participacao
    (papel_expedicap, data_confirmacao, valor_diaria, quantidade_dias, presenca,
     observacoes, pessoa_id, exped_id)
SELECT 'PESQUISADOR', CURRENT_DATE, 250.00, 2, FALSE,
       'Participacao na expedicao autorizada', p.id_pessoa, e.id_expedicao
FROM pessoa p CROSS JOIN expedicao e
WHERE p.cpf = '123.456.789-01' AND e.cod_exped = 'EXP20260000002'
ON CONFLICT (pessoa_id, exped_id) DO NOTHING;

INSERT INTO participacao
    (papel_expedicap, data_confirmacao, valor_diaria, quantidade_dias, presenca,
     observacoes, pessoa_id, exped_id)
SELECT 'GUIA', CURRENT_DATE, 300.00, 1, TRUE,
       'Participacao na expedicao concluida', p.id_pessoa, e.id_expedicao
FROM pessoa p CROSS JOIN expedicao e
WHERE p.cpf = '234.567.890-12' AND e.cod_exped = 'EXP20260000003'
ON CONFLICT (pessoa_id, exped_id) DO NOTHING;

-- Uso de equipamento e coleta somente na expedicao planejada.
INSERT INTO utilizacao_equipamento
    (responsavel_id, equip_id, exped_id, datahora_retirada, previsao_devolucao,
     data_devolucao, estado_saida, estado_retorno, custo_avaria)
SELECT p.id_pessoa, eq.id_equipamento, e.id_expedicao,
       CURRENT_TIMESTAMP + INTERVAL '14 days', CURRENT_DATE + 16,
       NULL, 'BOM', NULL, NULL
FROM pessoa p CROSS JOIN equipamento eq CROSS JOIN expedicao e
WHERE p.cpf = '234.567.890-12' AND eq.cod_patrimonial = 'EQ0001'
  AND e.cod_exped = 'EXP20260000001'
  AND NOT EXISTS (
      SELECT 1 FROM utilizacao_equipamento u
      WHERE u.responsavel_id = p.id_pessoa
        AND u.equip_id = eq.id_equipamento
        AND u.exped_id = e.id_expedicao
  );

INSERT INTO coleta_cientifica
    (setor_id, pesquisador_id, data_hora, metodo_empregado, descricao_ponto,
     temperatura, umidade_relativa, profundidade, obs, situacao_validacao,
     expedicao_id)
SELECT s.id_setor, pes.id_pessoa, CURRENT_TIMESTAMP,
       'Medicao e registro em campo', 'Ponto proximo a entrada',
       22.50, 0.750, 4.500, 'Coleta de demonstracao', 'EM_ABERTO', e.id_expedicao
FROM setor_pesquisa s
JOIN caverna c ON c.id_caverna = s.caverna_id
JOIN pessoa pes ON pes.cpf = '123.456.789-01'
JOIN expedicao e ON e.cod_exped = 'EXP20260000001'
WHERE c.cod_cad_ambiental = 'PB0001'
  AND s.denominacao = 'Galeria Principal'
  AND NOT EXISTS (
      SELECT 1 FROM coleta_cientifica cc
      WHERE cc.expedicao_id = e.id_expedicao
        AND cc.metodo_empregado = 'Medicao e registro em campo'
  );

INSERT INTO amostra_cientifica
    (cod_amostra, categoria, massa, volume, unidade_medida, data_acondicionamento,
     condicao_conservacao, material_perigoso, fotografia, observacoes, coleta_id)
SELECT 'AM0001', 'GEOLOGICA', 125.500000, NULL, 'G', CURRENT_DATE,
       'BOA', FALSE, NULL, 'Amostra demonstrativa sem risco', cc.id_coleta_cientifica
FROM coleta_cientifica cc
WHERE cc.metodo_empregado = 'Medicao e registro em campo'
ON CONFLICT (cod_amostra) DO NOTHING;

COMMIT;

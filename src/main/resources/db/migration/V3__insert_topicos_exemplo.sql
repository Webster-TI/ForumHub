-- Inserindo tópicos de exemplo vinculados ao admin (id = 1)

INSERT INTO topicos (titulo, mensagem, data_criacao, status, ativo, autor_id)
VALUES
('Erro ao tentar autenticar no sistema',
 'Estou enfrentando dificuldades para logar mesmo com as credenciais corretas.',
 NOW(), 'ABERTO', true, 1),

('Dúvida sobre configuração do Spring Boot',
 'Alguém pode explicar como configurar variáveis de ambiente no application.properties?',
 NOW(), 'ABERTO', true, 1),

('Problema com mapeamento JPA',
 'Minha entidade não está persistindo corretamente no banco, alguém já passou por isso?',
 NOW(), 'ABERTO', true, 1);

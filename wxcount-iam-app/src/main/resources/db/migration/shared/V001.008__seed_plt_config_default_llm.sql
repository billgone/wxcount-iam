INSERT INTO plt_config (config_key, config_value, description)
SELECT 'chat_model',
       '{"model_name":"tangka-chat-azure","provider":"litellm","display_name":"Tangka Chat (Azure)","max_tokens":4096,"temperature":0.7}',
       '平台默认 Chat 模型配置（Azure；生产由 plt_admin 更新）'
WHERE NOT EXISTS (
    SELECT 1 FROM plt_config
    WHERE config_key = 'chat_model' AND deleted_at IS NULL
);

INSERT INTO plt_config (config_key, config_value, description)
SELECT 'embedding_model',
       '{"model_name":"tangka-embedding-jina","provider":"litellm","dimensions":1024,"display_name":"Tangka Embedding (Jina v3)"}',
       '平台默认 Embedding 模型配置（Jina v3，1024 维；生产由 plt_admin 更新）'
WHERE NOT EXISTS (
    SELECT 1 FROM plt_config
    WHERE config_key = 'embedding_model' AND deleted_at IS NULL
);

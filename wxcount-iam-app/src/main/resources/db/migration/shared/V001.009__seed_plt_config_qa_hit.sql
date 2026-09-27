INSERT INTO plt_config (config_key, config_value, description)
SELECT 'qa_hit_threshold',
       '{"value": 0.7}',
       'QA 命中阈值默认值（design D5 业界佐证：semantic search 召回常见阈值）'
WHERE NOT EXISTS (
    SELECT 1 FROM plt_config
    WHERE config_key = 'qa_hit_threshold' AND deleted_at IS NULL
);

INSERT INTO plt_config (config_key, config_value, description)
SELECT 'qa_hit_behavior',
       '{"value": "direct-answer"}',
       'QA 命中行为默认值（direct-answer：直返标准答案）'
WHERE NOT EXISTS (
    SELECT 1 FROM plt_config
    WHERE config_key = 'qa_hit_behavior' AND deleted_at IS NULL
);

INSERT INTO plt_config (config_key, config_value, description)
SELECT 'qa_max_direct_answers',
       '{"value": 3}',
       'QA 直返上限默认值（保守值）'
WHERE NOT EXISTS (
    SELECT 1 FROM plt_config
    WHERE config_key = 'qa_max_direct_answers' AND deleted_at IS NULL
);

INSERT INTO plt_config (config_key, config_value, description)
SELECT 'qa_fallback_to_rag',
       '{"value": true}',
       'QA 低置信是否回退 RAG 默认值（true：默认启用回退）'
WHERE NOT EXISTS (
    SELECT 1 FROM plt_config
    WHERE config_key = 'qa_fallback_to_rag' AND deleted_at IS NULL
);

# Segurança e criptografia

| Ameaça | Controlo | Limite |
|---|---|---|
| Outro aplicativo ou cópia de armazenamento | sandbox, URI grants mínimos, envelope AES-GCM, sem miniaturas abertas para conteúdo protegido | documento exportado em claro tem protecção fora do controlo da app |
| Perda/limpeza/reinstalação | DEK por documento, envelope local vinculado ao Keystore, envelope de recuperação independente com salt/KDF e backup versionado | sem credencial e chave sobrevivente, recuperação pode ser impossível |
| Telemóvel desbloqueado, captura de ecrã | BiometricPrompt/credencial para abrir conteúdo protegido e FLAG_SECURE onde aplicável | captura externa e dispositivo comprometido ficam fora da garantia |
| PDF/imagem/ZIP hostil | parsing isolado em processo, dimensões e expansão orçamentadas, timeout, procura por nomes canónicos, sem abertura automática de links/scripts e validação MIME pelo conteúdo | parser precisa de actualizações e fuzz com corpus de teste inofensivo |
| Logs, backup, telemetria | telemetria por allowlist, exclusões de backup para segredos, canais sem OCR ou caminhos sensíveis | revisar SDK e comportamento automático em release |

Gerar AES-GCM por documento com nonce único por chave, AAD com versão, identificador e índice quando chunked. A autenticação de cada bloco e manifesto evita reordenação ou truncamento silenciosos. KEK do Keystore com autenticação conforme capacidades da API/hardware. Usar prompt compatível em API antigas e testar combinações de credencial e biometria; mudanças no dispositivo podem invalidar chaves. Avaliar Argon2id com memória/tempo medidos, ou PBKDF2-HMAC-SHA-256 quando necessário para interoperabilidade. Registar parâmetros por envelope, limitar tentativas na UI e explicar que um atacante com cópia pode testar offline. RSA-OAEP/ECC entram apenas em casos de envelopamento/certificado específicos; núcleo de volumes usa simétrica. Rotação de KEK reembrulha DEKs transaccionalmente. A política não inclui bloqueio automático por inactividade.

PDF protegido interoperável é exportação com cifra e credencial aceites em leitores independentes. Recuperação própria usa envelope separado sobre conteúdo controlado pela SCAN - New, possivelmente com as credenciais interoperáveis embrulhadas quando a política autorizar. Em PDF externo cifrado exigir credencial válida. Pastas protegidas aplicam as mesmas regras também ao índice, previews e nomes, conforme classificação. Cobrir Keystore indisponível, reboot, perda, reinstalação, rotação, credencial errada, corrupção e nonce. [Fontes](39_SOURCES.md#seguranca).

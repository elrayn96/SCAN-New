# POC-09 | security

**Estado.** AES-GCM no host com rejeição de alteração; API Android, Keystore e restauro pendentes.

**Candidatos.** Keystore, envelope de recuperação e exportação interoperável.

## Procedimento

1. Confirmar ambiente e seguir [protocolo comum](../../../docs/technical-research/30_BENCHMARK_METHODOLOGY.md).
2. Criar fixture com conteúdo sintético. Proteger, reabrir por biometria/credencial, mudar configuração, limpar dados e recuperar por envelope independente. Testar troca de dados cifrados/metadata, chave errada e alteração de blocos.
3. Exportar medições por cenário e anotar versão, corpus, ABI, build e falhas.

**Métricas e aceitação.** Falha fechada em fixtures inválidas, sucesso só com credenciais autorizadas, latência KDF, cobertura API 26/36, interoperabilidade.

## Ensaio de host

Executar `python3 ../host_suite.py` a partir desta pasta, conforme [dependências](../README.md). O script corre a suite e o cenário correspondente consta da sua saída JSON.

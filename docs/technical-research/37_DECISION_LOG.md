# Decisões desta investigação

| ID | Decisão de estudo | Motivo / reversibilidade |
|---|---|---|
| D1 | Correcção híbrida e portas isoladas | decisões de motores reversíveis depois das provas |
| D2 | Views e CameraX como baseline | menor esforço inicial de medição e compatibilidade; comparar candidatos |
| D3 | Uma tarefa pesada e tiles em 2 GB | hipótese conservadora; optimizar após medir A06 e segundo aparelho |
| D4 | SAF inicial com autorização persistente | guardar sem selector repetido, sujeito a provider |
| D5 | Retoma por página, staging e journal | recuperabilidade quando commit multiplataforma não é atómico |
| D6 | Estimativas em MB decimais | tornar os gates de 10/20 MB verificáveis |
| D7 | Ensaios host sintéticos | manter progresso sem Android SDK/device, com limites explícitos |
| D8 | ARM32 e ARM64 no universal de referência | preservar linha de base; x86 para desenvolvimento |
| D9 | Mantidos gates de manuscrito, Changana, censura e PDF estrutural | proteger cobertura integral e orientar POCs antes da selecção |
| D10 | ZIP com estrutura autónoma da Fase 00-B | tornar reproduzível e preservar material da 00-A |

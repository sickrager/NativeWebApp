# NativeWebApp v1.16.0 (Português (Brasil))

O NativeWebApp é um projeto de código aberto independente, publicado sob GPL-3.0. Existe apenas uma versão do aplicativo; os APKs pré-compilados estão disponíveis na página de versões do GitHub.

## Notas da versão v1.16.0

- Novo: backup completo criptografado: todos os web apps, incluindo suas configurações e a ordem, além das configurações globais, podem ser exportados em um único arquivo protegido por senha e importados no mesmo ou em outro dispositivo; a chave é derivada com Argon2id, o arquivo é criptografado com AES-256-GCM, os web apps importados sempre são criados como novas entradas e mantêm seu endereço original (resolves #273)
- Novo: lembretes de backup: quando a última exportação do backup completo tem mais de 30 dias, o app mostra um aviso discreto para criar um novo backup criptografado; o lembrete pode ser desativado permanentemente nas configurações e os dados nunca saem do dispositivo (resolves #262)

Notas completas (inglês): RELEASE_NOTES.md

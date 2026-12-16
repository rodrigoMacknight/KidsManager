# Mudanças de dezembro de 2026

Branch: `melhorias-jogabilidade`, criada a partir do commit `1a139e7` da `main`.
Cada assunto está em um commit separado, para poder ser desfeito.

| # | Commit | O que mudou |
|---|---|---|
| 1 | `838e229` | **Pausar em todas as mensagens.** A mensagem de boas-vindas não pausava. |
| 2 | `4a17b39` | **Arrastar crianças.** As silhuetas não se acumulam mais, e clicar no chão não prende a criança no colo da babá. |
| 3 | `9c1f95d` | **Saúde se recupera.** +1 a cada 2 dias com fome e higiene em 50 ou mais. |
| 4 | `f01102e` | **Traços da Nurturer.** 13 não tinham efeito. First Aid e Quick Hands também mudaram. |
| 5 | `6395fa4` | **Traços do Schemer.** 12 não tinham efeito. Inclui o mercado negro. Overcharge Elon e Shortcuts também mudaram. |
| 6 | `c5f70f8` | **Cada partida começa do zero.** Melhorias da loja passavam para a partida seguinte. |
| 7 | `02fdba7` | **Jogo salvo completo.** Renda, taxas, poderes usados, eventos e exames se perdiam ao carregar. |

O efeito atual de cada traço está em [`archetypes.md`](archetypes.md).

## Como desfazer

`git revert` cria um commit novo que desfaz outro. Nada some do histórico.
Antes de começar, confira com `git status` se não há mudanças sem commit.

**Os commits 1, 2, 6 e 7 podem ser desfeitos sozinhos:**

```
git revert 838e229
```

**Os commits 3, 4 e 5 dependem dos que vieram depois.** Desfaça do mais novo para o mais antigo, até chegar nele:

```
# 5 (Schemer)
git revert 02fdba7 c5f70f8 6395fa4

# 4 (Nurturer e Schemer)
git revert 02fdba7 c5f70f8 6395fa4 f01102e

# 3 (saúde, Nurturer e Schemer)
git revert 02fdba7 c5f70f8 6395fa4 f01102e 9c1f95d
```

Esses comandos também desfazem as correções 6 e 7.

**Se aparecer conflito**, `git revert --abort` volta tudo como estava.

**Para só testar o jogo antigo**, sem desfazer nada: `git switch main`. Para voltar: `git switch melhorias-jogabilidade`.

## Ajustar sem desfazer

- **Recuperação de saúde:** em `domain/Kid.java`, mude `REGEN_HEALTH_PER_DAY`. Com `0f`, ela desliga.
- **Preços e tempos das ações:** em `action/KidsActions.java`, no método `resetForNewRun()`.

## O que foi testado

Tudo foi testado em simulação automática, que não faz parte do repositório. Falta avaliar a dificuldade jogando, e a versão Android não foi testada.

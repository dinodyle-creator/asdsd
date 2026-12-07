# NotaPainel — 0.2.0

Aplicativo Android offline de notas e frequência. A interface web está em `app/src/main/assets/index.html` e também funciona em um navegador moderno. Não contém dados escolares reais. Não solicita acesso à internet.

## Compilar o APK pelo GitHub
1. Extraia o ZIP do projeto. Crie um repositório novo no GitHub (preferencialmente privado) ou use um repositório vazio.
2. Envie **todos** os arquivos e pastas do projeto à raiz do repositório, incluindo `.github/workflows/build-apk.yml` (pastas ocultas podem não aparecer no seletor de arquivos). Você também pode fazer `git add .` e `git commit -m "NotaPainel"` e enviar ao repositório.
3. Na aba Actions, escolha `Compilar APK` e, se necessário, `Run workflow`. O push para main/master também aciona o fluxo.
4. Após sucesso, abra a execução e baixe o artefato `NotaPainel-APK`. Extraia `app-debug.apk` e instale no Android. A compilação debug usa uma assinatura de teste; builds diferentes podem usar chaves diferentes, portanto faça backup antes de reinstalar.

## Compilar localmente
Instale JDK 17, Android SDK Platform 35, Build Tools 35.0.0 e Gradle 8.9 (ou abra o projeto no Android Studio e configure Gradle 8.9). Execute `gradle :app:assembleDebug`. Resultado: `app/build/outputs/apk/debug/app-debug.apk`. Não foi incluído Gradle Wrapper binário. A compilação Android ainda precisa ser executada e testada em um dispositivo.

## Uso
- **Painel:** visão geral por disciplina, metas e frequência registrada.
- **Notas:** adicione disciplinas e avaliações; nota bruta × peso. Meta padrão de 60 pontos por disciplina. Notas pendentes ficam em branco. Não use uma nota já ponderada com o peso original, para evitar multiplicar duas vezes.
- **Faltas:** informe total de aulas ministradas e faltas acumuladas. A frequência é `(aulas - faltas) / aulas × 100`. A frequência mínima não é presumida. Configure-a em Dados. Não equivale ao resultado oficial; as regras de recuperação, arredondamento e carga horária anual ainda não foram fornecidas.
- **Lançamentos:** registre notas, presenças e faltas ainda não publicadas, com data, observação e botão para desconsiderar sem excluir. Notas manuais coincidentes com uma nota preenchida na base (mesmo nome e etapa) são suspensas automaticamente; se a base contém uma avaliação pendente, a nota manual a substitui nos cálculos. Confira nomes, etapas e pesos. Cada presença acrescenta uma aula; cada falta acrescenta uma aula e uma falta. Ao atualizar a base, desative manualmente as presenças/faltas que já constam no portal, pois totais acumulados não identificam datas. Se as contagens base forem desconhecidas, a frequência permanece N/D; se estiver iniciando do zero, informe 0 aulas e 0 faltas na base.
- **Simular:** calcula a nota necessária e a pontuação projetada para uma avaliação.
- **Dados:** importar HTML/CSV, restaurar JSON, exportar backup, alterar metas. Importações HTML/CSV atualizam a base por nome de disciplina e nome/etapa da avaliação, preservando lançamentos manuais e registros ausentes no arquivo. Restaurar JSON substitui todos os dados; faça backup primeiro. O importador genérico trabalha com uma tabela por vez, de cabeçalho simples, com colunas mapeáveis. Não interpreta automaticamente estruturas com células mescladas, múltiplos quadros, páginas dinâmicas ou totais já calculados. CSV modelo pode ser baixado pelo app. Para importar várias tabelas, consolide-as antes em um CSV. Se o HTML contiver informações privadas, compartilhe apenas o necessário para adaptar o importador.

O armazenamento é local. A versão HTML precisa de um navegador que permita localStorage em arquivos locais; se não permitir, use a versão Android ou hospede localmente em um computador. Exporte backups regularmente.

## Testes
`node tests/calculos.cjs` verifica fórmulas, validação, importação CSV, valores pendentes e sintaxe JavaScript. Não substitui testes da interface, importação do portal real ou testes em Android.

## v0.3 — Q-Acadêmico e frequência
Importe HTML ou MHT/MHTML de Minhas Disciplinas Atualmente em Curso. A base de cada diário é atualizada por código; lançamentos manuais são preservados. Notas vazias são pendentes, pesos multiplicadores, notas acima do máximo publicadas são mantidas com aviso. A frequência global usa 75% de presença; limite de faltas = piso de 25% das aulas ministradas, projeção anual usa o maior entre previstas e ministradas de cada disciplina. A carga horária em horas é exibida separadamente. A meta individual é indicativa. A fórmula personalizada 75% de previstas + ministradas aparece separada, não como limite válido. Aulas manuais são novas aulas: desative-as quando entrarem no portal. Não contém dados pessoais do arquivo fornecido.

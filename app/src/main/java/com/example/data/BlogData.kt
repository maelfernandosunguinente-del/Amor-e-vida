package com.example.data

data class BlogArticle(
    val id: String,
    val title: String,
    val subtitle: String,
    val introParagraph: String,
    val mainContent: String,
    val definitions: List<PsychDefinition>,
    val readTimeMinutes: Int,
    val emoji: String,
    val tag: String
)

data class PsychDefinition(
    val term: String,
    val definition: String
)

object BlogRepository {
    val articles = listOf(
        BlogArticle(
            id = "psych_attraction_vulnerability",
            title = "A Psicologia da Atração e a Vulnerabilidade Emocional",
            subtitle = "Como construir conexões profundas e autênticas sem medo de rejeição",
            introParagraph = "Muitas vezes confundimos conquista com perfeição ou jogos mentais, mas a psicologia comportamental moderna demonstra que é na vulnerabilidade e na escuta ativa que os laços mais profundos se formam. Ao desarmar os mecanismos de defesa e cultivar a inteligência interpessoal, transformamos interações superficiais em relacionamentos saudáveis, seguros e emocionalmente recíprocos.",
            mainContent = """
                Quando tentamos parecer impecáveis, criamos uma barreira invisível que impede a intimidade genuína. A verdadeira atração humana não nasce de frases decoradas, mas da ressonância emocional.

                Estudos do psicólogo Arthur Aron comprovam que a reciprocidade na revelação pessoal gera proximidade instantânea. Ser capaz de expressar sentimentos, admitir inseguranças e validar as emoções do outro ativa o sistema límbico e libera ocitocina, o neurotransmissor da confiança e conexão afetiva.

                Dicas práticas para o dia a dia:
                1. Pratique a Escuta Empática: Ouça para compreender, não apenas para responder.
                2. Mostre Interesse Genuíno: Pergunte sobre paixões, medos e sonhos.
                3. Normalize a Imperfeição: Pessoas autênticas são magnéticas porque transmitem segurança.
            """.trimIndent(),
            definitions = listOf(
                PsychDefinition(
                    term = "Vulnerabilidade Emocional",
                    definition = "A capacidade de se expor emocionalmente com coragem e autenticidade, aceitando o risco de incerteza e rejeição em prol de vínculos verdadeiros."
                ),
                PsychDefinition(
                    term = "Efeito Pratfall (Pratfall Effect)",
                    definition = "Fenômeno psicológico no qual indivíduos altamente competentes tornam-se mais atraentes e simpáticos após cometerem pequenos erros humanos."
                ),
                PsychDefinition(
                    term = "Validação Emocional",
                    definition = "O ato de reconhecer, acolher e legitimar os sentimentos de outra pessoa sem julgamentos precipitados."
                )
            ),
            readTimeMinutes = 4,
            emoji = "🧠",
            tag = "Psicologia do Amor"
        ),
        BlogArticle(
            id = "self_esteem_imposter_syndrome",
            title = "A Arte da Autoestima Inabalável e o Diálogo Interno",
            subtitle = "Como reescrever suas narrativas mentais e silenciar a autocrítica destrutiva",
            introParagraph = "A maneira como você conversa consigo mesmo quando ninguém está olhando molda todas as áreas da sua vida, desde sua vida profissional até seus relacionamentos amorosos. Explorar os pilares da terapia cognitivo-comportamental (TCC) permite desconstruir crenças limitantes, substituir a autocrítica destrutiva pela autocompaixão e assumir com convicção o seu próprio valor no mundo.",
            mainContent = """
                A autoestima não é arrogância ou ilusão de invencibilidade; é a convicção serena de que você é digno de respeito, afeto e realização.

                Muitas pessoas sofrem com a Síndrome do Impostor, acreditando que seus sucessos são frutos de pura sorte e que a qualquer momento serão 'desmascaradas'. A neurociência nos ensina sobre a neuroplasticidade: o cérebro fortalece as vias neurais que mais usamos. Se praticamos autocrítica constante, ela se torna automática. Se cultivamos autocompaixão, desenvolvemos resiliência inquebrável.

                Passos para fortalecer sua autoestima:
                1. Identifique Distorções Cognitivas: Questione pensamentos do tipo 'tudo ou nada'.
                2. Separe Ação de Identidade: Cometer um erro não faz de você um fracasso.
                3. Comemore Pequenas Vitórias: O cérebro precisa de reforço positivo contínuo.
            """.trimIndent(),
            definitions = listOf(
                PsychDefinition(
                    term = "Autocompaixão",
                    definition = "Tratar a si mesmo com a mesma gentileza, cuidado e compreensão que você ofereceria a um bom amigo diante de falhas ou sofrimento."
                ),
                PsychDefinition(
                    term = "Síndrome do Impostor",
                    definition = "Padrão psicológico em que o indivíduo duvida de suas próprias realizações e tem um medo persistente e internalizado de ser exposto como uma fraude."
                ),
                PsychDefinition(
                    term = "Reestruturação Cognitiva",
                    definition = "Técnica da TCC que visa identificar, contestar e substituir padrões de pensamento negativos e distorcidos por perspectivas mais realistas e adaptativas."
                )
            ),
            readTimeMinutes = 5,
            emoji = "👑",
            tag = "Autoestima & Carreira"
        ),
        BlogArticle(
            id = "stress_mindfulness_digital_era",
            title = "Higiene Mental e Gestão da Ansiedade na Era Digital",
            subtitle = "Técnicas de regulação emocional e mindfulness para manter o equilíbrio diário",
            introParagraph = "Em um mundo hiperconectado e bombardeado por estímulos constantes, manter a mente calma e focada tornou-se um superpoder indispensável. Compreender a resposta neuroquímica do corpo ao estresse crônico é o primeiro passo para adotar micro-hábitos de atenção plena (mindfulness), preservar seus limites energéticos e cultivar uma paz interior inegociável.",
            mainContent = """
                O cérebro humano não foi desenhado para processar centenas de notificações, comparações em redes sociais e multitarefas ininterruptas. Esse estado de alerta permanente dispara cortisol e adrenalina, gerando ansiedade e fadiga mental.

                A 'Higiene Mental' envolve rituais diários para limpar o excesso de ruído psíquico. A prática de Mindfulness (Atenção Plena) treina a mente para ancorar no presente, desacelerando a frequência cardíaca e ativando o sistema nervoso parassimpático, responsável pelo relaxamento e cura do organismo.

                Práticas recomendadas para desintoxicação mental:
                1. Respiração Diafragmática 4-7-8: Inspire em 4 segundos, retenha em 7 e expire lentamente em 8.
                2. Jejum de Notificações: Estabeleça a primeira e a última hora do dia livres de telas.
                3. Estabeleça Limites Saudáveis: Dizer 'não' para o que sobrecarrega é dizer 'sim' para sua saúde mental.
            """.trimIndent(),
            definitions = listOf(
                PsychDefinition(
                    term = "Mindfulness (Atenção Plena)",
                    definition = "O estado mental de consciência focada no momento presente, com abertura, curiosidade e sem julgamentos precipitados."
                ),
                PsychDefinition(
                    term = "Higiene Mental",
                    definition = "Conjunto de hábitos, atitudes e práticas preventivas que preservam o equilíbrio psicológico e a saúde emocional do indivíduo."
                ),
                PsychDefinition(
                    term = "Sistema Nervoso Parassimpático",
                    definition = "Divisão do sistema nervoso autônomo responsável pelo estado de repouso, digestão, recuperação física e redução do estresse."
                )
            ),
            readTimeMinutes = 4,
            emoji = "🕊️",
            tag = "Bem-Estar & Mindfulness"
        )
    )
}

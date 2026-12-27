package com.navi.byd.kids

data class KidsVideo(val title: String, val query: String)
data class KidsStory(val title: String, val text: String)

class KidsQuizEngine {
    private val questions = listOf(
        "Qual é o maior planeta do sistema solar?" to "Júpiter",
        "Quantos dias tem uma semana?" to "Sete dias",
        "Qual animal é o rei da selva?" to "Leão",
        "De que cor é o céu num dia de sol?" to "Azul",
        "Quantas rodas tem um carro comum?" to "Quatro rodas",
        "Qual é o planeta vermelho?" to "Marte",
        "Qual som o cachorro faz?" to "Au au",
        "Quantos dedos temos em uma mão?" to "Cinco dedos",
        "Qual animal tem o pescoço bem comprido?" to "A girafa",
        "Qual é a cor da banana madura?" to "Amarela",
        "Qual animal adora comer cenoura e pula?" to "O coelho",
        "O que aparece no céu depois da chuva com várias cores?" to "O arco-íris",
        "Qual fruta é vermelha por fora e tem semente preta?" to "A melancia ou o morango",
        "Quantos olhos você tem?" to "Dois olhos",
        "Qual animal vive na água e tem nadadeiras?" to "O peixe"
    )

    val stories = listOf(
        KidsStory(
            "O Ursinho Curioso",
            "Era uma vez um ursinho chamado Tico que adorava olhar as nuvens. Um dia, ele viu uma nuvem em formato de sorvete e chamou os amigos da floresta para imaginar sabores. Cada um escolheu o seu, e todos deram muitas risadas antes de voltarem para casa bem felizes."
        ),
        KidsStory(
            "A Estrela Dorminhoca",
            "Lá no alto do céu vivia uma estrelinha que sempre bocejava cedo. A Lua, muito carinhosa, cantou uma musiquinha baixinha e cobriu o céu com um cobertor azul escuro. Assim, a estrelinha piscou devagar e teve os sonhos mais doces da noite."
        ),
        KidsStory(
            "O Carrinho Azul",
            "Um carrinho azul chamado Zuzu adorava passear pelas ruas da cidade. Todo dia ele acenava para os pássaros, parava no sinal vermelho para ajudar as pessoas a atravessarem e sempre voltava para a garagem feliz por ter ajudado todo mundo no caminho."
        ),
        KidsStory(
            "O Coelhinho e a Chuva",
            "Quando começou a chover, o coelhinho Pipoca abriu seu guarda-chuva amarelo e foi pular nas poças d'água. Ele encontrou um patinho que também adorava chuva, e os dois brincaram de barquinho de folha até o sol voltar a brilhar no céu."
        )
    )

    val videos = listOf(
        KidsVideo("Galinha Pintadinha", "Galinha Pintadinha musicas infantis"),
        KidsVideo("Mundo Bita", "Mundo Bita musicas infantis"),
        KidsVideo("Bolofofos", "Bolofofos musicas infantis"),
        KidsVideo("Baby Shark (PT)", "Baby Shark portugues infantil"),
        KidsVideo("Patati Patatá", "Patati Patata melhores musicas"),
        KidsVideo("Peppa Pig", "Peppa Pig episodios portugues"),
        KidsVideo("Masha e o Urso", "Masha e o Urso portugues"),
        KidsVideo("Músicas de Ninar", "musicas de ninar bebe infantil")
    )

    private var idx = 0

    fun start(): String {
        idx = 0
        return "Modo Infantil ativado! ${questions[idx].first}"
    }

    fun currentQuestion(): String = questions[idx].first

    fun nextQuestion(): String {
        idx = (idx + 1) % questions.size
        return questions[idx].first
    }

    fun currentAnswer(): String = "A resposta é: ${questions[idx].second}!"
}

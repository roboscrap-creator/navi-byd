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
            "Era uma vez um ursinho chamado Tico que adorava olhar as nuvens no céu da floresta. Toda tarde ele deitava na grama verdinha e ficava imaginando formatos diferentes. Um dia, ele viu uma nuvem enorme em formato de sorvete de casquinha e correu para chamar os amigos: o esquilo, o passarinho e a raposinha. Cada um escolheu seu sabor favorito, de morango, chocolate ou baunilha, e todos deram muitas risadas antes de voltarem para casa bem felizes e com a barriga cheia de mel."
        ),
        KidsStory(
            "A Estrela Dorminhoca",
            "Lá no alto do céu vivia uma estrelinha muito fofa chamada Lili, que sempre bocejava antes de todo mundo. Enquanto as outras estrelas gostavam de piscar a noite inteira, Lili só queria se enrolar no seu cobertor macio de nuvem. A Lua, que era muito carinhosa, começou a cantar uma musiquinha bem baixinha e cobriu o céu com um véu azul escuro cheio de brilhos. Assim, a estrelinha fechou os olhinhos devagar e teve os sonhos mais doces e tranquilos de toda a galáxia."
        ),
        KidsStory(
            "O Carrinho Azul",
            "Um carrinho azul muito simpático chamado Zuzu adorava passear pelas ruas da cidade logo cedo. Todo dia ele buzinava bem baixinho para dar bom dia aos pássaros, parava certinho no sinal vermelho para ajudar as famílias a atravessarem a faixa e sempre oferecia carona para o vento fresco da manhã. Quando o sol se punha, Zuzu voltava devagarinho para a garagem, limpinho e feliz, sabendo que tinha feito o dia de muita gente ainda mais alegre."
        ),
        KidsStory(
            "O Coelhinho e a Chuva",
            "Quando as primeiras gotinhas de chuva começaram a cair, o coelhinho Pipoca abriu seu guarda-chuva amarelo e saiu pulando pelas poças d'água no quintal. No caminho, ele encontrou um patinho todo animado que também adorava o som da chuva. Os dois pegaram folhas grandes de árvore e brincaram de fazer barquinhos navegarem pelo riacho. Quando o sol finalmente voltou a brilhar, um arco-íris gigante apareceu no céu para aplaudir a amizade deles."
        ),
        KidsStory(
            "A Joaninha sem Pintinha",
            "Uma pequena joaninha chamada Nina acordou certa manhã e percebeu que tinha perdido uma de suas pintinhas pretas. Ela voou pelo jardim perguntando para a formiga, para a abelha e para o caracol se alguém tinha visto a pintinha. Nenhum deles tinha achado, mas a borboleta deu uma ideia brilhante: usar uma gotinha de orvalho que refletia a luz do sol. Nina ficou tão feliz com seu novo brilho especial que voou dançando o dia inteiro."
        ),
        KidsStory(
            "O Elefantinho que Queria Voar",
            "Dudu era um elefantinho muito alegre que adorava observar os passarinhos voando alto. Um dia ele tentou balançar suas orelhas bem grandes para ver se saía do chão, mas acabou dando um pulinho engraçado e caindo sentado no feno fofinho. Sua mamãe riu com carinho e explicou que ele era forte para correr, brincar na água e dar os melhores abraços com a tromba. Dudu percebeu que não precisava voar para ser o elefantinho mais feliz da savana."
        ),
        KidsStory(
            "O Trem da Alegria",
            "Numa estação bem colorida vivia um trenzinho chamado Piuí. Ele não carregava coisas pesadas, só levava risadas, músicas e caixas de brinquedos para as crianças das cidades vizinhas. Quando o trem passava apitando pi-uí, todos acenavam das janelas e cantavam juntos. Ao final de cada viagem, o trenzinho descansava ouvindo o som dos grilos, já sonhando com a próxima aventura do dia seguinte."
        ),
        KidsStory(
            "A Tartaruguinha Apressada",
            "Filó era uma tartaruguinha diferente de todas as outras: ela sempre queria fazer tudo correndo. Um dia, apostou uma corrida até o pé de jabuticaba com os amigos da lagoa. No meio do caminho, quase tropeçou numa pedrinha e aprendeu que andar devagar permite enxergar as flores bonitas, sentir o cheirinho da grama e chegar ao destino com segurança. Desde então, Filó aproveita cada passinho sem nenhuma pressa."
        ),
        KidsStory(
            "O Gatinho Músico",
            "O gatinho Mingau tinha um talento secreto: ele adorava bater as patinhas em potes de plástico para fazer som de tambor. Logo o cachorro virou o cantor com seus uivos alegres e o passarinho fez a flauta com seus assobios. Juntos, eles formaram a banda do quintal e davam shows toda tarde de domingo, deixando o bairro inteiro sorrindo e batendo palmas no ritmo da música."
        ),
        KidsStory(
            "A Borboleta Colorida",
            "No alto de uma árvore vivia uma lagartinha curiosa que adorava provar folhas novinhas. Depois de dormir bastante dentro do seu casulo quentinho, ela acordou com duas asas lindas, cheias de azul, amarelo e cor-de-rosa. Voando bem alto sobre o jardim, a nova borboleta agradeceu ao sol e saiu visitando cada florzinha para espalhar cor e alegria por todo lado."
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

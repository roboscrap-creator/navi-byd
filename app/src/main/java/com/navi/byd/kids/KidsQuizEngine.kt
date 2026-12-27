package com.navi.byd.kids

class KidsQuizEngine {
    private val q = listOf(
        "Qual é o maior planeta do sistema solar?" to "Júpiter",
        "Quantos dias tem uma semana?" to "Sete dias",
        "Qual animal é o rei da selva?" to "Leão",
        "De que cor é o céu num dia de sol?" to "Azul",
        "Quantas rodas tem um carro comum?" to "Quatro rodas",
        "Qual é o planeta vermelho?" to "Marte"
    )
    private var i = 0
    fun start(): String { i = 0; return "Modo Infantil ativado! ${q[i].first}" }
    fun nextQuestion(): String { i = (i + 1) % q.size; return "Próxima: ${q[i].first}" }
    fun currentAnswer(): String = "A resposta é: ${q[i].second}!"
}

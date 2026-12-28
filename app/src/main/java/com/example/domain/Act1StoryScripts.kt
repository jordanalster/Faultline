package com.example.domain

/**
 * Registry of authored multi-beat Act 1 sortie scripts keyed by [Contract.id].
 * Populated in subsequent content passes (OP-1A through OP-1F); returns null when a contract
 * falls back to the procedural story engine.
 */
object Act1StoryScripts {

    private val scripts: Map<String, AuthoredSortieScript> = mapOf(
        "act1_a_viaduct" to Act1Op1AScript.build(),
        "act1_b_scrapyard" to Act1Op1BScript.build(),
        "act1_c_ashpipe" to Act1Op1CScript.build(),
        "act1_d_quarry" to Act1Op1DScript.build(),
        "act1_e_convoy" to Act1Op1EScript.build(),
        "act1_f_rail" to Act1Op1FScript.build()
    )

    fun scriptFor(contractId: String): AuthoredSortieScript? = scripts[contractId]

    fun hasScript(contractId: String): Boolean = contractId in scripts
}

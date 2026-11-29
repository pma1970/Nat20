package com.mastropaolo.grimoirednd.data

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.mastropaolo.grimoirednd.model.*
import java.io.OutputStream
import java.util.Locale

/**
 * Generates a clean multi-page A4 printable PDF of a CharacterSheet completely offline
 * using Android's built-in PdfDocument API (zero external libraries).
 */
object PdfSheetExporter {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 36f
    private const val CONTENT_W = PAGE_W - MARGIN * 2

    fun exportToStream(character: CharacterSheet, output: OutputStream) {
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 26, 36)
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(166, 38, 50)
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 30, 34)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 45, 50)
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(105, 105, 115)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(205, 200, 190)
            strokeWidth = 1f
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(244, 240, 232)
            style = Paint.Style.FILL
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_H - MARGIN) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
                canvas = page.canvas
                y = MARGIN
            }
        }

        fun drawWrapped(text: String, paint: Paint, x: Float = MARGIN, maxWidth: Float = CONTENT_W, lineHeight: Float = 12.5f) {
            for (paragraph in text.split("\n")) {
                val words = paragraph.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                if (words.isEmpty()) {
                    y += lineHeight * 0.5f
                    continue
                }
                var line = StringBuilder()
                for (w in words) {
                    val candidate = if (line.isEmpty()) w else "$line $w"
                    if (paint.measureText(candidate) <= maxWidth) {
                        line = StringBuilder(candidate)
                    } else {
                        ensureSpace(lineHeight)
                        canvas.drawText(line.toString(), x, y, paint)
                        y += lineHeight
                        line = StringBuilder(w)
                    }
                }
                if (line.isNotEmpty()) {
                    ensureSpace(lineHeight)
                    canvas.drawText(line.toString(), x, y, paint)
                    y += lineHeight
                }
            }
        }

        fun drawSectionTitle(title: String) {
            ensureSpace(26f)
            y += 6f
            canvas.drawText(title.uppercase(Locale.ITALIAN), MARGIN, y, sectionPaint)
            y += 4f
            canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, linePaint)
            y += 12f
        }

        // Header Banner
        canvas.drawRoundRect(MARGIN, y, PAGE_W - MARGIN, y + 54f, 8f, 8f, boxPaint)
        canvas.drawText(character.name, MARGIN + 12f, y + 23f, titlePaint)
        val sub = listOfNotNull(
            character.classSummary.ifBlank { null },
            character.species.ifBlank { null },
            character.background.ifBlank { null },
            character.alignment.ifBlank { null }
        ).joinToString(" • ")
        canvas.drawText(sub, MARGIN + 12f, y + 39f, mutedPaint)
        val rightHeader = "Nat20 • ${character.ruleset.label}" +
            if (character.playerName.isNotBlank()) " • ${character.playerName}" else ""
        val rhW = mutedPaint.measureText(rightHeader)
        canvas.drawText(rightHeader, PAGE_W - MARGIN - 10f - rhW, y + 18f, mutedPaint)
        y += 66f

        // Combat Vitals Strip
        val c = character.combat
        val vitals = listOf(
            "CA" to "${c.effectiveArmorClass}",
            "PF" to "${c.currentHp}/${c.effectiveMaxHp}" + if (c.tempHp > 0) " (+${c.tempHp})" else "",
            "Iniziativa" to formatSigned(character.initiativeBonus),
            "Velocità" to c.speedText.substringBefore(" ("),
            "Comp." to formatSigned(character.proficiencyBonus),
            "Dadi Vita" to "${character.hitDiceAvailable}/${character.totalLevel} (${character.hitDiceSummary})"
        )
        val tileW = CONTENT_W / vitals.size
        vitals.forEachIndexed { idx, (lbl, valStr) ->
            val left = MARGIN + idx * tileW
            canvas.drawRoundRect(left + 2f, y, left + tileW - 2f, y + 36f, 6f, 6f, boxPaint)
            canvas.drawText(lbl, left + 7f, y + 12f, mutedPaint)
            canvas.drawText(valStr, left + 7f, y + 28f, boldPaint)
        }
        y += 46f

        // Ability Scores & Saving Throws
        drawSectionTitle("Caratteristiche & Tiri Salvezza")
        val abW = CONTENT_W / 6f
        Ability.entries.forEachIndexed { idx, ab ->
            val left = MARGIN + idx * abW
            val score = character.abilityScore(ab)
            val mod = formatSigned(character.abilityModifier(ab))
            val save = formatSigned(character.savingThrowBonus(ab))
            val profStar = if (ab in character.savingThrowProficiencies) "●" else "○"
            canvas.drawRoundRect(left + 2f, y, left + abW - 2f, y + 48f, 6f, 6f, boxPaint)
            canvas.drawText("${ab.shortIt} ($score)", left + 7f, y + 13f, mutedPaint)
            canvas.drawText(mod, left + 7f, y + 28f, boldPaint)
            canvas.drawText("TS $profStar $save", left + 7f, y + 42f, bodyPaint)
        }
        y += 58f
        if (character.savingThrowNotes.isNotBlank()) {
            drawWrapped("Note TS: ${character.savingThrowNotes}", mutedPaint)
        }
        if (c.defenses.isNotEmpty() || c.fiendishResilienceType.isNotBlank()) {
            val defs = c.defenses + listOfNotNull(
                c.fiendishResilienceType.takeIf { it.isNotBlank() }?.let { "Fiendish Resilience attiva: $it" }
            )
            drawWrapped("Difese & Resistenze: ${defs.joinToString(" • ")}", bodyPaint)
        }
        drawWrapped(
            "Passivi: Percezione ${character.passiveSkill(Skill.PERCEPTION)}, Intuizione ${character.passiveSkill(Skill.INSIGHT)}, Indagare ${character.passiveSkill(Skill.INVESTIGATION)}" +
                if (c.senses.isNotEmpty()) " • Sensi: ${c.senses.joinToString(", ")}" else "",
            mutedPaint
        )

        // Skills (2 columns)
        drawSectionTitle("Abilità")
        val half = (Skill.entries.size + 1) / 2
        val colW = CONTENT_W / 2f
        val startSkillY = y
        ensureSpace(half * 13f + 8f)
        for (i in 0 until half) {
            val rowY = startSkillY + i * 13f
            val leftSkill = Skill.entries[i]
            val lp = when (character.skillProficiencies[leftSkill] ?: ProficiencyLevel.NONE) {
                ProficiencyLevel.NONE -> "○"
                ProficiencyLevel.HALF -> "½"
                ProficiencyLevel.PROFICIENT -> "●"
                ProficiencyLevel.EXPERTISE -> "★"
            }
            canvas.drawText("$lp ${leftSkill.nameIt} (${leftSkill.ability.shortIt}): ${formatSigned(character.skillBonus(leftSkill))}", MARGIN, rowY, bodyPaint)

            val rightIdx = i + half
            if (rightIdx < Skill.entries.size) {
                val rs = Skill.entries[rightIdx]
                val rp = when (character.skillProficiencies[rs] ?: ProficiencyLevel.NONE) {
                    ProficiencyLevel.NONE -> "○"
                    ProficiencyLevel.HALF -> "½"
                    ProficiencyLevel.PROFICIENT -> "●"
                    ProficiencyLevel.EXPERTISE -> "★"
                }
                canvas.drawText("$rp ${rs.nameIt} (${rs.ability.shortIt}): ${formatSigned(character.skillBonus(rs))}", MARGIN + colW, rowY, bodyPaint)
            }
        }
        y = startSkillY + half * 13f + 6f

        // Attacks
        if (character.attacks.isNotEmpty()) {
            drawSectionTitle("Attacchi & Trucchetti")
            character.attacks.forEach { atk ->
                drawWrapped(
                    "• ${atk.name}  |  Colpire ${atk.hitBonus}  |  Danni ${atk.damage} ${atk.damageType}" +
                        if (atk.notes.isNotBlank()) " — ${atk.notes}" else "",
                    bodyPaint
                )
            }
        }

        // Resources
        if (character.resources.isNotEmpty()) {
            drawSectionTitle("Risorse & Usi Limitati")
            character.resources.forEach { r ->
                drawWrapped(
                    "• ${r.name} (${r.current}/${r.max} • ${r.recovery.label})" +
                        if (r.description.isNotBlank()) ": ${r.description}" else "",
                    bodyPaint
                )
            }
        }

        // Spellcasting
        character.spellcasting?.takeIf { it.enabled || it.spells.isNotEmpty() }?.let { sc ->
            drawSectionTitle("Grimorio — ${sc.classLabel.ifBlank { "Magia" }} (${sc.ability.shortIt} • CD ${character.spellSaveDc()} • Attacco ${formatSigned(character.spellAttackBonus())})")
            sc.pactMagic?.let { p ->
                drawWrapped("Pact Magic (Riposo Breve): ${p.available}/${p.maxSlots} slot di ${p.slotLevel}° livello", boldPaint)
            }
            if (sc.standardSlots.any { it.maxSlots > 0 }) {
                val slotsStr = sc.standardSlots.filter { it.maxSlots > 0 }.joinToString(" | ") {
                    "${it.level}°: ${it.available}/${it.maxSlots}"
                }
                drawWrapped("Slot Standard (Riposo Lungo): $slotsStr", boldPaint)
            }
            val grouped = sc.spells.sortedWith(compareBy<SpellEntry> { it.level }.thenBy { it.name }).groupBy { it.level }
            grouped.forEach { (lvl, list) ->
                ensureSpace(18f)
                y += 3f
                canvas.drawText(if (lvl == 0) "Trucchetti:" else "Livello $lvl:", MARGIN, y, boldPaint)
                y += 12f
                list.forEach { sp ->
                    val tags = listOfNotNull(
                        if (sp.ritual) "[R]" else null,
                        if (sp.concentration) "[C]" else null,
                        sp.saveOrAttack.ifBlank { null }
                    ).joinToString(" ")
                    val summary = sp.notes.ifBlank { sp.description.take(120) }
                    drawWrapped("• ${sp.name} $tags (${sp.castingTime}, ${sp.range}, ${sp.duration}) — $summary", bodyPaint)
                }
            }
        }

        // Features & Traits
        if (character.features.isNotEmpty()) {
            drawSectionTitle("Capacità, Tratti & Talenti")
            character.features.forEach { f ->
                drawWrapped("• ${f.name} [${f.category.label}]: ${f.description}", bodyPaint)
            }
        }

        // Proficiencies & Inventory
        drawSectionTitle("Competenze, Monete & Zaino")
        val prof = character.proficiencies
        val profParts = listOfNotNull(
            prof.armor.takeIf { it.isNotBlank() }?.let { "Armature: $it" },
            prof.weapons.takeIf { it.isNotBlank() }?.let { "Armi: $it" },
            prof.tools.takeIf { it.isNotBlank() }?.let { "Strumenti: $it" },
            prof.languages.takeIf { it.isNotBlank() }?.let { "Linguaggi: $it" }
        )
        if (profParts.isNotEmpty()) drawWrapped(profParts.joinToString("  •  "), bodyPaint)

        val inv = character.inventory
        drawWrapped(
            "Monete: ${inv.pp} PP, ${inv.gp} GP, ${inv.ep} EP, ${inv.sp} SP, ${inv.cp} CP  |  Peso: ${String.format(Locale.US, "%.1f", inv.totalWeightLb)} / ${character.encumberedLimitLb.toInt()} lb.  |  Sintonizzati: ${character.attunedItemCount}/3",
            boldPaint
        )
        inv.items.forEach { item ->
            val eqTag = buildString {
                if (item.equipped) append(" [Eq]")
                if (item.attuned) append(" [Sint.]")
            }
            drawWrapped("• ${item.name} x${item.quantity}$eqTag" + if (item.notes.isNotBlank()) " — ${item.notes}" else "", bodyPaint)
        }

        // Backstory & Notes
        if (character.profile.sessionNotes.isNotBlank() || character.profile.backstory.isNotBlank()) {
            drawSectionTitle("Storia & Note")
            if (character.profile.sessionNotes.isNotBlank()) {
                drawWrapped("Appunti: ${character.profile.sessionNotes}", bodyPaint)
            }
            if (character.profile.backstory.isNotBlank()) {
                drawWrapped(character.profile.backstory, bodyPaint)
            }
        }

        doc.finishPage(page)
        doc.writeTo(output)
        doc.close()
    }
}

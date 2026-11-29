package com.mastropaolo.grimoirednd.data

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.mastropaolo.grimoirednd.model.*
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates a complete, zero-truncation multi-page A4 printable PDF dossier of a CharacterSheet
 * completely offline using Android's built-in PdfDocument API (zero external libraries).
 * Covers every field of the character (stats, skills, combat/status, attacks, resources,
 * full spellbook with complete descriptions & components, traits/features, proficiencies,
 * full inventory with weights/notes, full profile/backstory, and Campaign Journal).
 */
object PdfSheetExporter {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 34f
    private const val FOOTER_H = 22f
    private const val MAX_Y = PAGE_H - MARGIN - FOOTER_H
    private const val CONTENT_W = PAGE_W - MARGIN * 2

    fun exportToStream(character: CharacterSheet, output: OutputStream) {
        val doc = PdfDocument()
        val exportDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALIAN).format(Date())

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 26, 36)
            textSize = 19f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(166, 38, 50)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(34, 42, 62)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(26, 26, 30)
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(42, 42, 48)
            textSize = 8.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(98, 100, 112)
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(166, 38, 50)
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(205, 198, 186)
            strokeWidth = 0.9f
        }
        val subtleLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(228, 224, 216)
            strokeWidth = 0.6f
        }
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 241, 234)
            style = Paint.Style.FILL
        }
        val boxBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(214, 208, 196)
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN

        fun drawFooter() {
            val fy = PAGE_H - MARGIN
            canvas.drawLine(MARGIN, fy - 12f, PAGE_W - MARGIN, fy - 12f, subtleLinePaint)
            val left = "Nat20 • ${character.name} (${character.classSummary})"
            val right = "Esportato il $exportDate • Pag. $pageNum"
            canvas.drawText(left, MARGIN, fy - 2f, mutedPaint)
            val rw = mutedPaint.measureText(right)
            canvas.drawText(right, PAGE_W - MARGIN - rw, fy - 2f, mutedPaint)
        }

        fun nextPage() {
            drawFooter()
            doc.finishPage(page)
            pageNum++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            canvas = page.canvas
            y = MARGIN
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > MAX_Y) {
                nextPage()
            }
        }

        fun splitLongWord(word: String, paint: Paint, maxWidth: Float): List<String> {
            if (paint.measureText(word) <= maxWidth) return listOf(word)
            val chunks = mutableListOf<String>()
            var start = 0
            while (start < word.length) {
                var end = word.length
                while (end > start + 1 && paint.measureText(word.substring(start, end)) > maxWidth) {
                    end--
                }
                chunks += word.substring(start, end)
                start = end
            }
            return chunks
        }

        fun drawWrapped(
            text: String,
            paint: Paint,
            x: Float = MARGIN,
            maxWidth: Float = CONTENT_W - (x - MARGIN),
            lineHeight: Float = 11.8f
        ) {
            for (rawParagraph in text.split("\n")) {
                val trimmed = rawParagraph.trim()
                if (trimmed.isEmpty()) {
                    y += lineHeight * 0.45f
                    continue
                }
                val words = trimmed.split(Regex("\\s+")).flatMap { splitLongWord(it, paint, maxWidth) }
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
            ensureSpace(28f)
            y += 7f
            canvas.drawText(title.uppercase(Locale.ITALIAN), MARGIN, y, sectionPaint)
            y += 4f
            canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, linePaint)
            y += 11f
        }

        fun drawLabeledBlock(label: String, content: String) {
            if (content.isBlank()) return
            ensureSpace(22f)
            canvas.drawText(label, MARGIN, y, boldPaint)
            y += 11f
            drawWrapped(content, bodyPaint, x = MARGIN + 6f)
            y += 3f
        }

        // 1. HEADER BANNER (Complete Character Identity)
        val headerH = 66f
        canvas.drawRoundRect(MARGIN, y, PAGE_W - MARGIN, y + headerH, 8f, 8f, boxPaint)
        canvas.drawRoundRect(MARGIN, y, PAGE_W - MARGIN, y + headerH, 8f, 8f, boxBorderPaint)
        val nameTitle = character.name + if (character.heroicInspiration) "  ★" else ""
        canvas.drawText(nameTitle, MARGIN + 11f, y + 22f, titlePaint)

        val classesDetailed = character.classes.joinToString(" / ") { entry ->
            val sub = if (entry.subclassName.isNotBlank()) " (${entry.subclassName})" else ""
            "${entry.className} ${entry.level}$sub [d${entry.hitDie}]"
        }
        val subLine1 = listOfNotNull(
            classesDetailed.ifBlank { null },
            character.species.ifBlank { null }
        ).joinToString(" • ")
        canvas.drawText(subLine1, MARGIN + 11f, y + 38f, boldPaint)

        val subLine2 = listOfNotNull(
            character.background.takeIf { it.isNotBlank() }?.let { "Background: $it" },
            character.alignment.takeIf { it.isNotBlank() }?.let { "Allineamento: $it" },
            character.faith.takeIf { it.isNotBlank() }?.let { "Fede: $it" },
            character.size.takeIf { it.isNotBlank() }?.let { "Taglia: $it" },
            character.experienceText.takeIf { it.isNotBlank() }?.let { "PE: $it" }
        ).joinToString(" • ")
        canvas.drawText(subLine2, MARGIN + 11f, y + 52f, mutedPaint)

        val rightHeader = "Nat20 • ${character.ruleset.label}" +
            if (character.playerName.isNotBlank()) " • ${character.playerName}" else ""
        val rhW = mutedPaint.measureText(rightHeader)
        canvas.drawText(rightHeader, PAGE_W - MARGIN - 10f - rhW, y + 17f, mutedPaint)
        if (character.heroicInspiration) {
            val inspText = "★ Ispirazione Eroica attiva"
            val iw = accentPaint.measureText(inspText)
            canvas.drawText(inspText, PAGE_W - MARGIN - 10f - iw, y + 30f, accentPaint)
        }
        y += headerH + 10f

        // 2. COMBAT VITALS & ACTIVE STATUS
        val c = character.combat
        val vitals = listOf(
            "CA" to "${c.effectiveArmorClass}" + if (c.tempAcBonus != 0) " (${formatSigned(c.tempAcBonus)})" else "",
            "PF" to "${c.currentHp}/${c.effectiveMaxHp}" + if (c.tempHp > 0) " (+${c.tempHp})" else "",
            "Iniziativa" to formatSigned(character.initiativeBonus),
            "Velocità" to c.speedText.substringBefore(" ("),
            "Comp." to formatSigned(character.proficiencyBonus),
            "Dadi Vita" to "${character.hitDiceAvailable}/${character.totalLevel} (${character.hitDiceSummary})"
        )
        val tileW = CONTENT_W / vitals.size
        vitals.forEachIndexed { idx, (lbl, valStr) ->
            val left = MARGIN + idx * tileW
            canvas.drawRoundRect(left + 1.5f, y, left + tileW - 1.5f, y + 36f, 6f, 6f, boxPaint)
            canvas.drawRoundRect(left + 1.5f, y, left + tileW - 1.5f, y + 36f, 6f, 6f, boxBorderPaint)
            canvas.drawText(lbl, left + 6f, y + 12f, mutedPaint)
            canvas.drawText(valStr, left + 6f, y + 27f, boldPaint)
        }
        y += 45f

        val combatDetails = mutableListOf<String>()
        if (c.armorClassNote.isNotBlank() || c.tempAcBonus != 0) {
            val acParts = listOfNotNull(
                "CA base ${c.armorClass}",
                c.armorClassNote.takeIf { it.isNotBlank() },
                c.tempAcBonus.takeIf { it != 0 }?.let {
                    "Bonus temp ${formatSigned(it)}" + if (c.tempAcLabel.isNotBlank()) " (${c.tempAcLabel})" else ""
                }
            )
            combatDetails += "Dettaglio CA: ${acParts.joinToString(" • ")}"
        }
        if (c.tempMaxHpBonus != 0 || c.tempHp > 0) {
            val hpParts = listOfNotNull(
                "PF Max base ${c.maxHp}",
                c.tempMaxHpBonus.takeIf { it != 0 }?.let { "Bonus Max/Aid ${formatSigned(it)}" },
                c.tempHp.takeIf { it > 0 }?.let { "PF Temporanei +$it" }
            )
            combatDetails += "Dettaglio PF: ${hpParts.joinToString(" • ")}"
        }
        if (c.speedText.contains("(") || c.speedText.contains(",")) {
            combatDetails += "Velocità completa: ${c.speedText}"
        }
        if (!c.concentratingOn.isNullOrBlank()) {
            drawWrapped("CONCENTRAZIONE ATTIVA: ${c.concentratingOn}", accentPaint)
        }
        if (c.conditions.isNotEmpty()) {
            drawWrapped("Condizioni attive: ${c.conditions.joinToString(", ")}", accentPaint)
        }
        if (c.exhaustionLevel > 0) {
            drawWrapped("Indebolimento attivo: Livello ${c.exhaustionLevel}/6", accentPaint)
        }
        if (c.currentHp <= 0 || c.deathSaveSuccesses > 0 || c.deathSaveFailures > 0) {
            combatDetails += "TS contro la Morte: Successi ${c.deathSaveSuccesses}/3 • Fallimenti ${c.deathSaveFailures}/3"
        }
        combatDetails.forEach { drawWrapped(it, bodyPaint) }

        // 3. ABILITY SCORES & SAVING THROWS
        drawSectionTitle("Caratteristiche, Tiri Salvezza, Difese & Sensi")
        ensureSpace(54f)
        val abW = CONTENT_W / 6f
        Ability.entries.forEachIndexed { idx, ab ->
            val left = MARGIN + idx * abW
            val score = character.abilityScore(ab)
            val mod = formatSigned(character.abilityModifier(ab))
            val save = formatSigned(character.savingThrowBonus(ab))
            val profStar = if (ab in character.savingThrowProficiencies) "●" else "○"
            canvas.drawRoundRect(left + 1.5f, y, left + abW - 1.5f, y + 48f, 6f, 6f, boxPaint)
            canvas.drawRoundRect(left + 1.5f, y, left + abW - 1.5f, y + 48f, 6f, 6f, boxBorderPaint)
            canvas.drawText("${ab.shortIt} ($score)", left + 6f, y + 13f, mutedPaint)
            canvas.drawText(mod, left + 6f, y + 28f, boldPaint)
            canvas.drawText("TS $profStar $save", left + 6f, y + 42f, bodyPaint)
        }
        y += 57f
        if (character.savingThrowNotes.isNotBlank()) {
            drawWrapped("Note Tiri Salvezza: ${character.savingThrowNotes}", bodyPaint)
        }
        if (c.defenses.isNotEmpty() || c.fiendishResilienceType.isNotBlank()) {
            val defs = c.defenses + listOfNotNull(
                c.fiendishResilienceType.takeIf { it.isNotBlank() }?.let { "Fiendish Resilience attiva: $it" }
            )
            drawWrapped("Difese & Resistenze: ${defs.joinToString(" • ")}", bodyPaint)
        }
        drawWrapped(
            "Passivi: Percezione ${character.passiveSkill(Skill.PERCEPTION)} • Intuizione ${character.passiveSkill(Skill.INSIGHT)} • Indagare ${character.passiveSkill(Skill.INVESTIGATION)}" +
                if (c.senses.isNotEmpty()) "  |  Sensi: ${c.senses.joinToString(", ")}" else "",
            mutedPaint
        )

        // 4. ALL 18 SKILLS (2 columns — ensureSpace BEFORE capturing startSkillY!)
        drawSectionTitle("Abilità")
        val half = (Skill.entries.size + 1) / 2
        val colW = CONTENT_W / 2f
        ensureSpace(half * 12.8f + 16f)
        val startSkillY = y
        for (i in 0 until half) {
            val rowY = startSkillY + i * 12.8f
            val leftSkill = Skill.entries[i]
            val lp = skillSymbol(character.skillProficiencies[leftSkill] ?: ProficiencyLevel.NONE)
            val lCustom = character.customSkillBonuses[leftSkill]?.takeIf { it != 0 }?.let { " [extra ${formatSigned(it)}]" } ?: ""
            canvas.drawText(
                "$lp ${leftSkill.nameIt} (${leftSkill.ability.shortIt}): ${formatSigned(character.skillBonus(leftSkill))}$lCustom",
                MARGIN,
                rowY,
                bodyPaint
            )

            val rightIdx = i + half
            if (rightIdx < Skill.entries.size) {
                val rs = Skill.entries[rightIdx]
                val rp = skillSymbol(character.skillProficiencies[rs] ?: ProficiencyLevel.NONE)
                val rCustom = character.customSkillBonuses[rs]?.takeIf { it != 0 }?.let { " [extra ${formatSigned(it)}]" } ?: ""
                canvas.drawText(
                    "$rp ${rs.nameIt} (${rs.ability.shortIt}): ${formatSigned(character.skillBonus(rs))}$rCustom",
                    MARGIN + colW,
                    rowY,
                    bodyPaint
                )
            }
        }
        y = startSkillY + half * 12.8f + 2f
        drawWrapped("Legenda: ○ Nessuna • ½ Mezza • ● Competenza • ★ Maestria", mutedPaint)

        // 5. ATTACKS & CANTRIPS
        if (character.attacks.isNotEmpty()) {
            drawSectionTitle("Attacchi & Trucchetti (${character.attacks.size})")
            character.attacks.forEach { atk ->
                ensureSpace(16f)
                val header = "• ${atk.name} [${atk.category.label}]  —  Colpire: ${atk.hitBonus}  |  Danni: ${atk.damage} ${atk.damageType}".trim()
                drawWrapped(header, boldPaint)
                if (atk.notes.isNotBlank()) {
                    drawWrapped(atk.notes, bodyPaint, x = MARGIN + 10f)
                }
                y += 1.5f
            }
        }

        // 6. CLASS RESOURCES & LIMITED USES
        if (character.resources.isNotEmpty()) {
            drawSectionTitle("Risorse & Usi Limitati (${character.resources.size})")
            character.resources.forEach { r ->
                ensureSpace(16f)
                val cat = r.category.takeIf { it.isNotBlank() }?.let { " [$it]" } ?: ""
                drawWrapped("• ${r.name}$cat — ${r.current}/${r.max} (${r.recovery.label})", boldPaint)
                if (r.description.isNotBlank()) {
                    drawWrapped(r.description, bodyPaint, x = MARGIN + 10f)
                }
                y += 1.5f
            }
        }

        // 7. COMPLETE SPELLBOOK (Zero truncation: full descriptions, components, damage, source, prepared state)
        character.spellcasting?.takeIf { it.enabled || it.spells.isNotEmpty() }?.let { sc ->
            drawSectionTitle(
                "Grimorio Completo — ${sc.classLabel.ifBlank { "Magia" }} (${sc.ability.shortIt} • CD ${character.spellSaveDc()} • Attacco ${formatSigned(character.spellAttackBonus())} • ${sc.spells.size} incantesimi)"
            )
            sc.pactMagic?.let { p ->
                drawWrapped("Pact Magic (Riposo Breve): ${p.available}/${p.maxSlots} slot di ${p.slotLevel}° livello", boldPaint)
            }
            if (sc.standardSlots.any { it.maxSlots > 0 }) {
                val slotsStr = sc.standardSlots.filter { it.maxSlots > 0 }.joinToString("  |  ") {
                    "${it.level}° liv.: ${it.available}/${it.maxSlots}"
                }
                drawWrapped("Slot Incantesimo Standard (Riposo Lungo): $slotsStr", boldPaint)
            }
            val grouped = sc.spells.sortedWith(compareBy<SpellEntry> { it.level }.thenBy { it.name }).groupBy { it.level }
            grouped.forEach { (lvl, list) ->
                ensureSpace(22f)
                y += 4f
                canvas.drawText(
                    if (lvl == 0) "TRUCCHETTI (${list.size})" else "INCANTESIMI DI ${lvl}° LIVELLO (${list.size})",
                    MARGIN,
                    y,
                    subHeaderPaint
                )
                y += 11f
                list.forEach { sp ->
                    ensureSpace(24f)
                    val prepTag = when {
                        sp.level == 0 -> ""
                        sp.alwaysPrepared -> " [Sempre Prep.]"
                        sp.prepared -> " [Prep.]"
                        else -> " [Non prep.]"
                    }
                    val flags = listOfNotNull(
                        if (sp.ritual) "[Rituale]" else null,
                        if (sp.concentration) "[Conc.]" else null
                    ).joinToString(" ")
                    val srcTag = sp.source.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""
                    val titleLine = "• ${sp.name}$prepTag" + (if (flags.isNotBlank()) " $flags" else "") + srcTag
                    drawWrapped(titleLine, boldPaint)

                    val meta = listOfNotNull(
                        sp.castingTime.takeIf { it.isNotBlank() }?.let { "Lancio: $it" },
                        sp.range.takeIf { it.isNotBlank() }?.let { "Gittata: $it" },
                        sp.components.takeIf { it.isNotBlank() }?.let { "Comp.: $it" },
                        sp.duration.takeIf { it.isNotBlank() }?.let { "Durata: $it" },
                        sp.saveOrAttack.takeIf { it.isNotBlank() }?.let { "TS/Att.: $it" },
                        sp.damageFormula.takeIf { it.isNotBlank() }?.let { "Dadi: $it" }
                    ).joinToString(" • ")
                    if (meta.isNotBlank()) {
                        drawWrapped(meta, mutedPaint, x = MARGIN + 10f, lineHeight = 10.6f)
                    }
                    if (sp.notes.isNotBlank() && sp.notes.trim() != sp.description.trim()) {
                        drawWrapped("Sintesi: ${sp.notes}", bodyPaint, x = MARGIN + 10f, lineHeight = 11.2f)
                    }
                    if (sp.description.isNotBlank()) {
                        drawWrapped(sp.description, bodyPaint, x = MARGIN + 10f, lineHeight = 11.2f)
                    }
                    y += 3f
                }
            }
        }

        // 8. FEATURES, TRAITS, INVOCATIONS, METAMAGIC & FEATS (Complete descriptions)
        if (character.features.isNotEmpty()) {
            drawSectionTitle("Capacità, Tratti, Invocazioni & Talenti (${character.features.size})")
            character.features.forEach { f ->
                ensureSpace(20f)
                val extras = listOfNotNull(
                    f.category.label,
                    f.source.takeIf { it.isNotBlank() },
                    f.actionType.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                drawWrapped("• ${f.name} [$extras]", boldPaint)
                if (f.description.isNotBlank()) {
                    drawWrapped(f.description, bodyPaint, x = MARGIN + 10f)
                }
                y += 2.5f
            }
        }

        // 9. PROFICIENCIES, CURRENCY & FULL INVENTORY
        drawSectionTitle("Competenze, Monete & Zaino")
        val prof = character.proficiencies
        if (prof.armor.isNotBlank()) drawWrapped("Armature: ${prof.armor}", bodyPaint)
        if (prof.weapons.isNotBlank()) drawWrapped("Armi: ${prof.weapons}", bodyPaint)
        if (prof.tools.isNotBlank()) drawWrapped("Strumenti: ${prof.tools}", bodyPaint)
        if (prof.languages.isNotBlank()) drawWrapped("Linguaggi: ${prof.languages}", bodyPaint)
        y += 3f

        val inv = character.inventory
        drawWrapped(
            "Monete: ${inv.pp} PP • ${inv.gp} MO (GP) • ${inv.ep} ME (EP) • ${inv.sp} MA (SP) • ${inv.cp} MR (CP)",
            boldPaint
        )
        drawWrapped(
            "Peso trasportato: ${String.format(Locale.US, "%.1f", inv.totalWeightLb)} / ${character.encumberedLimitLb.toInt()} lb.  |  Oggetti Sintonizzati: ${character.attunedItemCount}/3  |  Totale voci: ${inv.items.size}",
            mutedPaint
        )
        y += 2f
        inv.items.forEach { item ->
            ensureSpace(15f)
            val tags = buildString {
                if (item.equipped) append(" [Equip.]")
                if (item.attuned) append(" [Sint.]")
            }
            val weightStr = if (item.weightLb > 0.0) {
                val totalW = item.weightLb * item.quantity.coerceAtLeast(1)
                " (${String.format(Locale.US, "%.1f", totalW)} lb.)"
            } else {
                ""
            }
            drawWrapped("• ${item.name} ×${item.quantity}$weightStr$tags", boldPaint)
            if (item.notes.isNotBlank()) {
                drawWrapped(item.notes, bodyPaint, x = MARGIN + 10f)
            }
            y += 1.5f
        }

        // 10. COMPLETE PROFILE, ROLEPLAY & BACKSTORY
        val p = character.profile
        val hasProfile = listOf(
            p.appearance, p.personalityTraits, p.ideals, p.bonds,
            p.flaws, p.allies, p.backstory, p.sessionNotes
        ).any { it.isNotBlank() }
        if (hasProfile) {
            drawSectionTitle("Profilo, Personalità & Storia del Personaggio")
            drawLabeledBlock("Aspetto Fisico", p.appearance)
            drawLabeledBlock("Tratti di Personalità", p.personalityTraits)
            drawLabeledBlock("Ideali", p.ideals)
            drawLabeledBlock("Legami", p.bonds)
            drawLabeledBlock("Difetti", p.flaws)
            drawLabeledBlock("Alleati & Organizzazioni", p.allies)
            drawLabeledBlock("Storia del Personaggio", p.backstory)
            drawLabeledBlock("Appunti di Sessione", p.sessionNotes)
        }

        // 11. CAMPAIGN JOURNAL (Sessions, NPCs, Quests)
        if (character.journalEntries.isNotEmpty()) {
            drawSectionTitle("Diario di Campagna (${character.journalEntries.size} voci)")
            character.journalEntries.forEach { entry ->
                ensureSpace(20f)
                val datePart = entry.dateLabel.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                val donePart = if (entry.completed) " [Completata]" else ""
                drawWrapped("• [${entry.category.label}] ${entry.title}$datePart$donePart", boldPaint)
                if (entry.content.isNotBlank()) {
                    drawWrapped(entry.content, bodyPaint, x = MARGIN + 10f)
                }
                y += 2.5f
            }
        }

        drawFooter()
        doc.finishPage(page)
        doc.writeTo(output)
        doc.close()
    }

    private fun skillSymbol(level: ProficiencyLevel): String = when (level) {
        ProficiencyLevel.NONE -> "○"
        ProficiencyLevel.HALF -> "½"
        ProficiencyLevel.PROFICIENT -> "●"
        ProficiencyLevel.EXPERTISE -> "★"
    }
}

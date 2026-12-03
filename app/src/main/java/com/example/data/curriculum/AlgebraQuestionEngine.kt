package com.example.data.curriculum

import com.example.data.model.QuizDifficulty

/**
 * Generates up to 200 mathematically verified, structurally varied unique tasks
 * for each of the 8 Algebra lessons (zero duplicate prompts within a lesson).
 */
object AlgebraQuestionEngine {

    const val MAX_QUESTIONS_PER_LESSON = 200

    fun generateForLesson(topic: AlgebraTopic, count: Int = MAX_QUESTIONS_PER_LESSON): List<QuizQuestion> {
        val target = count.coerceIn(1, MAX_QUESTIONS_PER_LESSON)
        val generated = ArrayList<QuizQuestion>(target)
        val seenPrompts = HashSet<String>(target)
        var index = 0
        while (generated.size < target && index < target * 10) {
            val q = buildQuestion(topic, index)
            if (q.options.size == 4 && q.options.distinct().size == 4 && seenPrompts.add(q.prompt)) {
                generated.add(q)
            }
            index++
        }
        return generated
    }

    private fun buildQuestion(topic: AlgebraTopic, idx: Int): QuizQuestion {
        val difficulty = when (idx % 3) {
            0 -> QuizDifficulty.EASY
            1 -> QuizDifficulty.MEDIUM
            else -> QuizDifficulty.HARD
        }
        return when (topic) {
            AlgebraTopic.LINEAR_EQUATIONS -> buildLinearQuestion(idx, difficulty)
            AlgebraTopic.QUADRATIC_EQUATIONS -> buildQuadraticQuestion(idx, difficulty)
            AlgebraTopic.EXPRESSIONS_IDENTITIES -> buildExpressionQuestion(idx, difficulty)
            AlgebraTopic.FRACTIONS_PROPORTIONS -> buildFractionQuestion(idx, difficulty)
            AlgebraTopic.PERCENTAGES -> buildPercentQuestion(idx, difficulty)
            AlgebraTopic.FUNCTIONS_GRAPHS -> buildFunctionQuestion(idx, difficulty)
            AlgebraTopic.POWERS_ROOTS -> buildPowerQuestion(idx, difficulty)
            AlgebraTopic.INEQUALITIES_PROGRESSIONS -> buildProgressionQuestion(idx, difficulty)
        }
    }

    private fun makeOptions(correct: Int, offsets: List<Int>): Pair<List<String>, Int> {
        val unique = linkedSetOf(correct)
        for (off in offsets) {
            if (unique.size >= 4) break
            if (off != 0) unique.add(correct + off)
        }
        var extra = 1
        while (unique.size < 4) {
            unique.add(correct + extra++)
        }
        val list = unique.toList().sortedBy { ((it * 31 + correct * 7) and 0xFFFF) % 19 }.map { it.toString() }
        return list to list.indexOf(correct.toString())
    }

    private fun makeStringOptions(correct: String, distractors: List<String>, seed: Int): Pair<List<String>, Int> {
        val unique = linkedSetOf(correct)
        for (d in distractors) {
            if (unique.size >= 4) break
            if (d.isNotBlank()) unique.add(d)
        }
        var suffix = 1
        while (unique.size < 4) {
            unique.add("$correct (вар. ${suffix++})")
        }
        val items = unique.toList()
        val shift = seed % items.size
        val rotated = items.indices.map { i -> items[(i + shift) % items.size] }
        return rotated to rotated.indexOf(correct)
    }

    private fun buildLinearQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 4
        val step = idx / 4
        return when (variant) {
            0 -> {
                val a = 2 + (step % 8)          // 8
                val x = 2 + ((step / 8) % 12)   // 12
                val b = 3 + ((step / 96) % 11)  // 11 -> 1056 combos
                val c = a * x + b
                val (opts, ans) = makeOptions(x, listOf(-2, 2, 3, -1))
                QuizQuestion(
                    id = "gen_lin_$idx", subjectId = "algebra", lessonId = AlgebraTopic.LINEAR_EQUATIONS.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Найдите корень уравнения: ${a}x + $b = $c",
                    options = opts, correctIndex = ans,
                    explanation = "${a}x = $c - $b = ${c - b}, откуда x = ${c - b} : $a = $x.",
                    isGenerated = true
                )
            }
            1 -> {
                val c1 = 5 + (step % 6)
                val c2 = 1 + ((step / 6) % 3)
                val x = -6 + ((step / 18) % 14).let { if (it >= 6) it + 1 else it }
                val b1 = 2 + ((step / 252) % 9)
                val b2 = (c1 - c2) * x + b1
                val rhsSign = if (b2 >= 0) "+ $b2" else "- ${-b2}"
                val (opts, ans) = makeOptions(x, listOf(1, -1, 2, -3))
                QuizQuestion(
                    id = "gen_lin_$idx", subjectId = "algebra", lessonId = AlgebraTopic.LINEAR_EQUATIONS.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Решите уравнение с неизвестной в обеих частях: ${c1}x + $b1 = ${c2}x $rhsSign",
                    options = opts, correctIndex = ans,
                    explanation = "Переносим ${c2}x влево, $b1 вправо: ${c1 - c2}x = ${b2 - b1}, значит x = $x.",
                    isGenerated = true
                )
            }
            2 -> {
                val k = 2 + (step % 6)
                val m = 1 + ((step / 6) % 8)
                val x = 3 + ((step / 48) % 12)
                val rhs = k * (x - m)
                val (opts, ans) = makeOptions(x, listOf(-1, 2, 4, -2))
                QuizQuestion(
                    id = "gen_lin_$idx", subjectId = "algebra", lessonId = AlgebraTopic.LINEAR_EQUATIONS.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Решите уравнение со скобками: $k(x - $m) = $rhs",
                    options = opts, correctIndex = ans,
                    explanation = "Делим обе части на $k: x - $m = ${x - m}, тогда x = ${x - m} + $m = $x.",
                    isGenerated = true
                )
            }
            else -> {
                val a = 3 + (step % 7)
                val b = 4 + ((step / 7) % 9)
                val x = 1 + ((step / 63) % 14)
                val rhs = a * x - b
                val (opts, ans) = makeOptions(x, listOf(2, -2, 1, 3))
                QuizQuestion(
                    id = "gen_lin_$idx", subjectId = "algebra", lessonId = AlgebraTopic.LINEAR_EQUATIONS.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "При каком x значение выражения ${a}x - $b равно $rhs?",
                    options = opts, correctIndex = ans,
                    explanation = "${a}x = $rhs + $b = ${rhs + b}, значит x = $x.",
                    isGenerated = true
                )
            }
        }
    }

    private fun buildQuadraticQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 4
        val step = idx / 4
        val r1 = 1 + (step % 12)
        val r2 = r1 + 1 + ((step / 12) % 9)
        val p = -(r1 + r2)
        val q = r1 * r2
        return when (variant) {
            0 -> {
                val (opts, ans) = makeOptions(r1 + r2, listOf(-(r1 + r2), q, r2 - r1, r1 + r2 + 2))
                QuizQuestion(
                    id = "gen_qd_$idx", subjectId = "algebra", lessonId = AlgebraTopic.QUADRATIC_EQUATIONS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "По теореме Виета найдите сумму корней уравнения x² ${if (p < 0) "- ${-p}" else "+ $p"}x + $q = 0",
                    options = opts, correctIndex = ans,
                    explanation = "Для x² + px + q = 0 сумма корней x₁ + x₂ = -p = ${r1 + r2}.",
                    isGenerated = true
                )
            }
            1 -> {
                val (opts, ans) = makeOptions(q, listOf(-q, r1 + r2, q + 2, q - 3))
                QuizQuestion(
                    id = "gen_qd_$idx", subjectId = "algebra", lessonId = AlgebraTopic.QUADRATIC_EQUATIONS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Найдите произведение корней уравнения x² - ${r1 + r2}x + $q = 0",
                    options = opts, correctIndex = ans,
                    explanation = "По теореме Виета произведение корней равно свободному члену c = $q.",
                    isGenerated = true
                )
            }
            2 -> {
                val disc = (r2 - r1) * (r2 - r1)
                val (opts, ans) = makeOptions(disc, listOf(disc + 4, disc + 8, r1 + r2, -disc))
                QuizQuestion(
                    id = "gen_qd_$idx", subjectId = "algebra", lessonId = AlgebraTopic.QUADRATIC_EQUATIONS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Вычислите дискриминант уравнения x² - ${r1 + r2}x + $q = 0",
                    options = opts, correctIndex = ans,
                    explanation = "D = b² - 4ac = (${r1 + r2})² - 4·$q = ${(r1 + r2) * (r1 + r2)} - ${4 * q} = $disc.",
                    isGenerated = true
                )
            }
            else -> {
                val (opts, ans) = makeOptions(r2, listOf(r1, -r2, r2 + 1, r1 + r2))
                QuizQuestion(
                    id = "gen_qd_$idx", subjectId = "algebra", lessonId = AlgebraTopic.QUADRATIC_EQUATIONS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Найдите больший корень уравнения x² - ${r1 + r2}x + $q = 0",
                    options = opts, correctIndex = ans,
                    explanation = "Корни уравнения равны $r1 и $r2 (так как $r1+$r2=${r1 + r2} и $r1·$r2=$q). Больший корень: $r2.",
                    isGenerated = true
                )
            }
        }
    }

    private fun buildExpressionQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 3
        val step = idx / 3
        return when (variant) {
            0 -> {
                val a = 15 + (step % 35)
                val b = 2 + ((step / 35) % 12)
                val valDiff = (a - b) * (a + b)
                val (opts, ans) = makeOptions(valDiff, listOf(20, -20, 100, -40))
                QuizQuestion(
                    id = "gen_exp_$idx", subjectId = "algebra", lessonId = AlgebraTopic.EXPRESSIONS_IDENTITIES.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Вычислите с помощью разности квадратов: $a² - $b²",
                    options = opts, correctIndex = ans,
                    explanation = "$a² - $b² = ($a - $b)($a + $b) = ${a - b} · ${a + b} = $valDiff.",
                    isGenerated = true
                )
            }
            1 -> {
                val a = 2 + (step % 7)
                val b = 1 + ((step / 7) % 8)
                val x = 1 + ((step / 56) % 6)
                val res = (a * x + b) * (a * x + b)
                val (opts, ans) = makeOptions(res, listOf(-a * x, b * 2, 10, -8))
                QuizQuestion(
                    id = "gen_exp_$idx", subjectId = "algebra", lessonId = AlgebraTopic.EXPRESSIONS_IDENTITIES.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Найдите значение выражения (${a}x + $b)² при x = $x",
                    options = opts, correctIndex = ans,
                    explanation = "${a}·$x + $b = ${a * x + b}; (${a * x + b})² = $res.",
                    isGenerated = true
                )
            }
            else -> {
                val k = 2 + (step % 9)
                val m = 1 + ((step / 9) % 11)
                val middle = 2 * k * m
                val last = m * m
                val correct = "${k * k}x² + ${middle}x + $last"
                val (opts, ans) = makeStringOptions(
                    correct,
                    listOf("${k * k}x² + $last", "${k * k}x² + ${k * m}x + $last", "${k}x² + ${middle}x + $last"),
                    idx
                )
                QuizQuestion(
                    id = "gen_exp_$idx", subjectId = "algebra", lessonId = AlgebraTopic.EXPRESSIONS_IDENTITIES.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Раскройте скобки по формуле квадрата суммы: (${k}x + $m)²",
                    options = opts, correctIndex = ans,
                    explanation = "(${k}x)² + 2·${k}x·$m + $m² = $correct.",
                    isGenerated = true
                )
            }
        }
    }

    private fun buildFractionQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 3
        val step = idx / 3
        return when (variant) {
            0 -> {
                val a = 2 + (step % 7)
                val b = 3 + ((step / 7) % 8)
                val factor = 2 + ((step / 56) % 8)
                val c = a * factor
                val ansVal = b * factor
                val (opts, ans) = makeOptions(ansVal, listOf(factor, -factor, 2, -3))
                QuizQuestion(
                    id = "gen_fr_$idx", subjectId = "algebra", lessonId = AlgebraTopic.FRACTIONS_PROPORTIONS.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Решите пропорцию: $a / $b = $c / x",
                    options = opts, correctIndex = ans,
                    explanation = "Числитель увеличился в $factor раза ($c : $a = $factor), значит x = $b · $factor = $ansVal.",
                    isGenerated = true
                )
            }
            1 -> {
                val d = 5 + (step % 11)
                val n1 = 1 + ((step / 11) % (d - 1))
                val n2 = 1 + ((step / 99) % (d - 1))
                val sum = n1 + n2
                val gcd = gcd(sum, d)
                val correct = if (d / gcd == 1) "${sum / gcd}" else "${sum / gcd}/${d / gcd}"
                val (opts, ans) = makeStringOptions(
                    correct,
                    listOf("${sum}/${d * 2}", "${sum + 1}/$d", "${sum + 2}/${d + 1}"),
                    idx
                )
                QuizQuestion(
                    id = "gen_fr_$idx", subjectId = "algebra", lessonId = AlgebraTopic.FRACTIONS_PROPORTIONS.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Сложите дроби и сократите ответ: $n1/$d + $n2/$d",
                    options = opts, correctIndex = ans,
                    explanation = "($n1 + $n2)/$d = $sum/$d. После сокращения на $gcd получаем $correct.",
                    isGenerated = true
                )
            }
            else -> {
                val p = 1 + (step % 6)
                val q = p + 1 + ((step / 6) % 6)
                val k = 2 + ((step / 36) % 9)
                val g = gcd(p, q)
                val rp = p / g
                val rq = q / g
                val correct = "$rp/$rq"
                val (opts, ans) = makeStringOptions(
                    correct,
                    listOf("$rq/$rp", "${rp + 1}/${rq + 1}", "$rp/${rq + 2}"),
                    idx
                )
                QuizQuestion(
                    id = "gen_fr_$idx", subjectId = "algebra", lessonId = AlgebraTopic.FRACTIONS_PROPORTIONS.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Сократите дробь: ${p * k}/${q * k}",
                    options = opts, correctIndex = ans,
                    explanation = "Сокращаем числитель и знаменатель на ${k * g}: получаем $correct.",
                    isGenerated = true
                )
            }
        }
    }

    private fun buildPercentQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 3
        val step = idx / 3
        return when (variant) {
            0 -> {
                val pctList = listOf(10, 15, 20, 25, 30, 40, 50, 75)
                val pct = pctList[step % pctList.size]
                val base = (2 + ((step / pctList.size) % 25)) * 20
                val ansVal = base * pct / 100
                val (opts, ans) = makeOptions(ansVal, listOf(10, -10, 20, -5))
                QuizQuestion(
                    id = "gen_pct_$idx", subjectId = "algebra", lessonId = AlgebraTopic.PERCENTAGES.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Найдите $pct% от числа $base",
                    options = opts, correctIndex = ans,
                    explanation = "$base · $pct / 100 = $ansVal.",
                    isGenerated = true
                )
            }
            1 -> {
                val discounts = listOf(10, 15, 20, 25, 30, 40)
                val discount = discounts[step % discounts.size]
                val price = (4 + ((step / discounts.size) % 30)) * 200
                val finalPrice = price * (100 - discount) / 100
                val (opts, ans) = makeOptions(finalPrice, listOf(price * discount / 100, 100, -100, 200))
                QuizQuestion(
                    id = "gen_pct_$idx", subjectId = "algebra", lessonId = AlgebraTopic.PERCENTAGES.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Товар стоил $price тг. После скидки $discount% какова новая цена?",
                    options = opts, correctIndex = ans,
                    explanation = "Новая цена составляет ${100 - discount}% от $price: $price · 0.${100 - discount} = $finalPrice тг.",
                    isGenerated = true
                )
            }
            else -> {
                val pctList = listOf(10, 20, 25, 40, 50, 80)
                val pct = pctList[step % pctList.size]
                val whole = (2 + ((step / pctList.size) % 25)) * 20
                val part = whole * pct / 100
                val (opts, ans) = makeOptions(whole, listOf(20, -20, 40, -10))
                QuizQuestion(
                    id = "gen_pct_$idx", subjectId = "algebra", lessonId = AlgebraTopic.PERCENTAGES.lessonId,
                    grade = 7, difficulty = diff,
                    prompt = "Известно, что $pct% некоторого числа равны $part. Найдите всё число.",
                    options = opts, correctIndex = ans,
                    explanation = "Число = $part : ($pct / 100) = $whole.",
                    isGenerated = true
                )
            }
        }
    }

    private fun buildFunctionQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 3
        val step = idx / 3
        return when (variant) {
            0 -> {
                val k = 2 + (step % 7)
                val b = 1 + ((step / 7) % 11)
                val x = -4 + ((step / 77) % 10)
                val y = k * x + b
                val (opts, ans) = makeOptions(y, listOf(2, -2, k, -k))
                QuizQuestion(
                    id = "gen_fn_$idx", subjectId = "algebra", lessonId = AlgebraTopic.FUNCTIONS_GRAPHS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Дана функция f(x) = ${k}x + $b. Найдите значение f($x).",
                    options = opts, correctIndex = ans,
                    explanation = "f($x) = $k·($x) + $b = ${k * x} + $b = $y.",
                    isGenerated = true
                )
            }
            1 -> {
                val a = 1 + (step % 4)
                val x0 = -5 + ((step / 4) % 11)
                val c = 2 + ((step / 44) % 9)
                val b = -2 * a * x0
                val bText = if (b >= 0) "+ ${b}x" else "- ${-b}x"
                val (opts, ans) = makeOptions(x0, listOf(-x0, x0 + 1, x0 - 2, x0 + 3))
                QuizQuestion(
                    id = "gen_fn_$idx", subjectId = "algebra", lessonId = AlgebraTopic.FUNCTIONS_GRAPHS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Найдите абсциссу x₀ вершины параболы y = ${if (a == 1) "" else "$a"}x² $bText + $c",
                    options = opts, correctIndex = ans,
                    explanation = "x₀ = -b / (2a) = -($b) / (2·$a) = $x0.",
                    isGenerated = true
                )
            }
            else -> {
                val k = 2 + (step % 8)
                val zero = 1 + ((step / 8) % 16)
                val b = -k * zero
                val (opts, ans) = makeOptions(zero, listOf(-zero, zero + 1, k, -k))
                QuizQuestion(
                    id = "gen_fn_$idx", subjectId = "algebra", lessonId = AlgebraTopic.FUNCTIONS_GRAPHS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Найдите нуль линейной функции y = ${k}x - ${-b}",
                    options = opts, correctIndex = ans,
                    explanation = "При y = 0 получаем ${k}x = ${-b}, откуда x = $zero.",
                    isGenerated = true
                )
            }
        }
    }

    private fun buildPowerQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 3
        val step = idx / 3
        return when (variant) {
            0 -> {
                val bases = listOf(2, 3, 5)
                val base = bases[step % bases.size]
                val m = 2 + ((step / 3) % 6)
                val n = 2 + ((step / 18) % 5)
                val resPow = 1 + ((step / 90) % 4)
                val k = m + n - resPow
                val ansVal = powInt(base, resPow)
                val (opts, ans) = makeOptions(ansVal, listOf(base, -base, ansVal * base, ansVal + base))
                QuizQuestion(
                    id = "gen_pw_$idx", subjectId = "algebra", lessonId = AlgebraTopic.POWERS_ROOTS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Вычислите: $base^$m · $base^$n : $base^$k",
                    options = opts, correctIndex = ans,
                    explanation = "$base^($m + $n - $k) = $base^$resPow = $ansVal.",
                    isGenerated = true
                )
            }
            1 -> {
                val a = 2 + (step % 11)
                val b = 2 + ((step / 11) % 11)
                val sq = a * a * b * b
                val ansVal = a * b
                val (opts, ans) = makeOptions(ansVal, listOf(a + b, 2, -2, ansVal + 4))
                QuizQuestion(
                    id = "gen_pw_$idx", subjectId = "algebra", lessonId = AlgebraTopic.POWERS_ROOTS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Вычислите квадратный корень: √(${a * a} · ${b * b})",
                    options = opts, correctIndex = ans,
                    explanation = "√${a * a} · √${b * b} = $a · $b = $ansVal (проверка: $ansVal² = $sq).",
                    isGenerated = true
                )
            }
            else -> {
                val rads = listOf(2, 3, 5, 7, 11)
                val m = rads[step % rads.size]
                val k = 2 + ((step / rads.size) % 16)
                val inside = k * k * m
                val correct = "${k}√$m"
                val (opts, ans) = makeStringOptions(
                    correct,
                    listOf("${k * k}√$m", "${m}√$k", "${k + 1}√$m"),
                    idx
                )
                QuizQuestion(
                    id = "gen_pw_$idx", subjectId = "algebra", lessonId = AlgebraTopic.POWERS_ROOTS.lessonId,
                    grade = 8, difficulty = diff,
                    prompt = "Вынесите множитель из-под знака корня: √$inside",
                    options = opts, correctIndex = ans,
                    explanation = "√$inside = √(${k * k} · $m) = ${k}√$m.",
                    isGenerated = true
                )
            }
        }
    }

    private fun buildProgressionQuestion(idx: Int, diff: QuizDifficulty): QuizQuestion {
        val variant = idx % 3
        val step = idx / 3
        return when (variant) {
            0 -> {
                val a1 = 2 + (step % 10)
                val d = 2 + ((step / 10) % 7)
                val n = 4 + ((step / 70) % 8)
                val an = a1 + (n - 1) * d
                val (opts, ans) = makeOptions(an, listOf(d, -d, a1, n))
                QuizQuestion(
                    id = "gen_pr_$idx", subjectId = "algebra", lessonId = AlgebraTopic.INEQUALITIES_PROGRESSIONS.lessonId,
                    grade = 9, difficulty = diff,
                    prompt = "В арифметической прогрессии a₁ = $a1, разность d = $d. Найдите a$n.",
                    options = opts, correctIndex = ans,
                    explanation = "a$n = a₁ + ($n - 1)·d = $a1 + ${n - 1}·$d = $an.",
                    isGenerated = true
                )
            }
            1 -> {
                val b1 = 1 + (step % 6)
                val q = 2 + ((step / 6) % 4)
                val n = 3 + ((step / 24) % 4)
                val bn = b1 * powInt(q, n - 1)
                val (opts, ans) = makeOptions(bn, listOf(q, bn + q, bn / q, bn * q))
                QuizQuestion(
                    id = "gen_pr_$idx", subjectId = "algebra", lessonId = AlgebraTopic.INEQUALITIES_PROGRESSIONS.lessonId,
                    grade = 9, difficulty = diff,
                    prompt = "В геометрической прогрессии b₁ = $b1, знаменатель q = $q. Найдите b$n.",
                    options = opts, correctIndex = ans,
                    explanation = "b$n = $b1 · $q^${n - 1} = $b1 · ${powInt(q, n - 1)} = $bn.",
                    isGenerated = true
                )
            }
            else -> {
                val a = 2 + (step % 8)
                val bound = 1 + ((step / 8) % 12)
                val rhs = -a * bound
                val correct = "x < $bound"
                val (opts, ans) = makeStringOptions(
                    correct,
                    listOf("x > $bound", "x < ${-bound}", "x > ${-bound}"),
                    idx
                )
                QuizQuestion(
                    id = "gen_pr_$idx", subjectId = "algebra", lessonId = AlgebraTopic.INEQUALITIES_PROGRESSIONS.lessonId,
                    grade = 9, difficulty = diff,
                    prompt = "Решите линейное неравенство: -${a}x > $rhs",
                    options = opts, correctIndex = ans,
                    explanation = "Делим на -$a и меняем знак неравенства на противоположный: x < $rhs / (-$a) = $bound.",
                    isGenerated = true
                )
            }
        }
    }

    private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)

    private fun powInt(base: Int, exp: Int): Int {
        var r = 1
        repeat(exp) { r *= base }
        return r
    }
}

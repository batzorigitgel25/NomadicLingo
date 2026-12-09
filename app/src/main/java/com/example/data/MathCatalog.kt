package com.example.data

import kotlin.math.abs
import kotlin.random.Random

enum class MathTopic(
    val id: String,
    val titleMn: String,
    val titleEn: String,
    val subtitleMn: String,
    val subtitleEn: String,
    val iconEmoji: String
) {
    ARITHMETIC(
        id = "arithmetic",
        titleMn = "Тооцоолол",
        titleEn = "Arithmetic",
        subtitleMn = "Нэмэх, хасах, үржих, хуваах",
        subtitleEn = "Addition, subtraction, multiplication, division",
        iconEmoji = "➕"
    ),
    FRACTIONS(
        id = "fractions",
        titleMn = "Бутархай ба %",
        titleEn = "Fractions & %",
        subtitleMn = "Хувь, аравтын ба энгийн бутархай",
        subtitleEn = "Percentages, decimals, and fractions",
        iconEmoji = "➗"
    ),
    ALGEBRA(
        id = "algebra",
        titleMn = "Алгебр ба Тэгшитгэл",
        titleEn = "Algebra",
        subtitleMn = "Тэгшитгэл бодох, зэрэг ба язгуур",
        subtitleEn = "Linear equations, powers, and square roots",
        iconEmoji = "✖️"
    ),
    GEOMETRY(
        id = "geometry",
        titleMn = "Геометр ба Хэмжилт",
        titleEn = "Geometry",
        subtitleMn = "Талбай, периметр, өнцөг ба Пифагор",
        subtitleEn = "Area, perimeter, angles, and Pythagoras",
        iconEmoji = "📐"
    )
}

enum class MathDifficulty(
    val id: String,
    val labelMn: String,
    val labelEn: String,
    val xpReward: Long
) {
    EASY("easy", "Хялбар", "Easy", 20L),
    MEDIUM("medium", "Дунд", "Medium", 30L),
    HARD("hard", "Ахисан", "Hard", 40L)
}

data class MathQuestion(
    val id: String,
    val topic: MathTopic,
    val difficulty: MathDifficulty,
    val questionMn: String,
    val questionEn: String,
    val expression: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanationMn: String,
    val explanationEn: String
)

data class MathFormulaCard(
    val id: String,
    val topic: MathTopic,
    val titleMn: String,
    val titleEn: String,
    val formula: String,
    val example: String,
    val explanationMn: String,
    val explanationEn: String
)

object MathCatalog {

    val formulaCards: List<MathFormulaCard> = listOf(
        MathFormulaCard(
            id = "math_f_1",
            topic = MathTopic.ARITHMETIC,
            titleMn = "Үйлдлийн дараалал (PEMDAS)",
            titleEn = "Order of Operations",
            formula = "( ) → aⁿ → × / ÷ → + / -",
            example = "4 + 3 × 5 = 4 + 15 = 19",
            explanationMn = "Эхлээд хаалт доторх, дараа нь зэрэг, үржих/хуваах, эцэст нь нэмэх/хасах үйлдлийг хийнэ.",
            explanationEn = "Evaluate parentheses first, then exponents, multiplication/division left-to-right, and finally addition/subtraction."
        ),
        MathFormulaCard(
            id = "math_f_2",
            topic = MathTopic.ARITHMETIC,
            titleMn = "Хуваарилах чанар",
            titleEn = "Distributive Property",
            formula = "a × (b + c) = a×b + a×c",
            example = "6 × 14 = 6×10 + 6×4 = 84",
            explanationMn = "Том тоог аравт ба нэгжээр задалж үржвэл цээжээр хурдан бодно.",
            explanationEn = "Splitting a larger factor into tens and ones makes mental multiplication much faster."
        ),
        MathFormulaCard(
            id = "math_f_3",
            topic = MathTopic.FRACTIONS,
            titleMn = "Хувь (Процент) олох",
            titleEn = "Finding Percentages",
            formula = "p% of N = (p ÷ 100) × N",
            example = "25% of 80 = 0.25 × 80 = 20",
            explanationMn = "25% нь 1/4, 50% нь 1/2, 10% нь 1/10-тэй тэнцүү тул хурдан тооцоолж болно.",
            explanationEn = "Remember key shortcuts: 25% = 1/4, 50% = 1/2, and 10% = 1/10 of a number."
        ),
        MathFormulaCard(
            id = "math_f_4",
            topic = MathTopic.FRACTIONS,
            titleMn = "Бутархай нэмэх",
            titleEn = "Adding Fractions",
            formula = "a/c + b/c = (a + b) / c",
            example = "2/5 + 1/5 = 3/5",
            explanationMn = "Ижил хуваарьтай бутархайг нэмэхдээ хүртвэрүүдийг нэмж, хуваарийг хэвээр үлдээнэ.",
            explanationEn = "When denominators match, add the numerators and keep the denominator unchanged."
        ),
        MathFormulaCard(
            id = "math_f_5",
            topic = MathTopic.ALGEBRA,
            titleMn = "Шугаман тэгшитгэл",
            titleEn = "Linear Equation",
            formula = "ax + b = c → x = (c - b) / a",
            example = "3x + 4 = 19 → 3x = 15 → x = 5",
            explanationMn = "Тогтмол тоог тэнцүүгийн нөгөө тал руу эсрэг тэмдгээр шилжүүлээд коэффициентэд хуваана.",
            explanationEn = "Move constants to the other side with the opposite sign, then divide by the coefficient of x."
        ),
        MathFormulaCard(
            id = "math_f_6",
            topic = MathTopic.ALGEBRA,
            titleMn = "Төгс квадрат ба Язгуур",
            titleEn = "Squares & Square Roots",
            formula = "a² = a × a  ↔  √(a²) = a",
            example = "12² = 144  →  √144 = 12",
            explanationMn = "Тооны квадрат гэдэг нь өөрийг нь өөрөөр нь үржүүлэхийг, харин язгуур нь эсрэг үйлдлийг илэрхийлнэ.",
            explanationEn = "Squaring multiplies a number by itself; the square root reverses that operation."
        ),
        MathFormulaCard(
            id = "math_f_7",
            topic = MathTopic.GEOMETRY,
            titleMn = "Тэгш өнцөгтийн талбай ба периметр",
            titleEn = "Rectangle Area & Perimeter",
            formula = "S = a × b   |   P = 2(a + b)",
            example = "a = 7, b = 4 → S = 28, P = 22",
            explanationMn = "Талбай нь урт өргөний үржвэр, периметр нь 4 талын нийлбэр юм.",
            explanationEn = "Area equals length times width; perimeter is the total distance around all four sides."
        ),
        MathFormulaCard(
            id = "math_f_8",
            topic = MathTopic.GEOMETRY,
            titleMn = "Гурвалжны талбай ба өнцөг",
            titleEn = "Triangle Area & Angle Sum",
            formula = "S = (a × h) ÷ 2   |   ∠A+∠B+∠C = 180°",
            example = "a = 10, h = 6 → S = 30",
            explanationMn = "Ямар ч гурвалжны дотоод 3 өнцгийн нийлбэр үргэлж 180° байна.",
            explanationEn = "The interior angles of every triangle always add up to 180°."
        ),
        MathFormulaCard(
            id = "math_f_9",
            topic = MathTopic.GEOMETRY,
            titleMn = "Пифагорын теорем",
            titleEn = "Pythagorean Theorem",
            formula = "a² + b² = c²",
            example = "3² + 4² = 9 + 16 = 25 = 5²",
            explanationMn = "Тэгш өнцөгт гурвалжны катетуудын квадратын нийлбэр гипотенузын квадраттай тэнцүү.",
            explanationEn = "In any right triangle, the sum of the squares of the two legs equals the square of the hypotenuse."
        )
    )

    fun generatePracticeSet(
        topic: MathTopic,
        difficulty: MathDifficulty,
        count: Int = 8,
        random: Random = Random.Default
    ): List<MathQuestion> {
        return (0 until count).map { idx ->
            when (topic) {
                MathTopic.ARITHMETIC -> generateArithmeticQuestion(idx, difficulty, random)
                MathTopic.FRACTIONS -> generateFractionPercentQuestion(idx, difficulty, random)
                MathTopic.ALGEBRA -> generateAlgebraQuestion(idx, difficulty, random)
                MathTopic.GEOMETRY -> generateGeometryQuestion(idx, difficulty, random)
            }
        }
    }

    private fun generateArithmeticQuestion(
        index: Int,
        difficulty: MathDifficulty,
        random: Random
    ): MathQuestion {
        val op = index % 4
        val expression: String
        val answer: Int
        val expMn: String
        val expEn: String

        when (difficulty) {
            MathDifficulty.EASY -> when (op) {
                0 -> {
                    val a = random.nextInt(12, 65)
                    val b = random.nextInt(11, 55)
                    answer = a + b
                    expression = "$a + $b = ?"
                    expMn = "$a дээр $b-ийг нэмбэл $answer болно."
                    expEn = "Adding $a and $b gives $answer."
                }
                1 -> {
                    val b = random.nextInt(10, 45)
                    val a = b + random.nextInt(12, 50)
                    answer = a - b
                    expression = "$a - $b = ?"
                    expMn = "$a-аас $b-ийг хасвал $answer үлдэнэ."
                    expEn = "Subtracting $b from $a gives $answer."
                }
                2 -> {
                    val a = random.nextInt(3, 12)
                    val b = random.nextInt(3, 12)
                    answer = a * b
                    expression = "$a × $b = ?"
                    expMn = "$a-г $b удаа үржүүлбэл $answer болно."
                    expEn = "$a multiplied by $b equals $answer."
                }
                else -> {
                    val b = random.nextInt(3, 11)
                    val q = random.nextInt(3, 12)
                    val a = b * q
                    answer = q
                    expression = "$a ÷ $b = ?"
                    expMn = "$b × $q = $a учраас $a ÷ $b = $q."
                    expEn = "Since $b × $q = $a, $a ÷ $b equals $q."
                }
            }

            MathDifficulty.MEDIUM -> when (op) {
                0 -> {
                    val a = random.nextInt(120, 460)
                    val b = random.nextInt(85, 340)
                    answer = a + b
                    expression = "$a + $b = ?"
                    expMn = "$a + $b = $answer."
                    expEn = "$a + $b = $answer."
                }
                1 -> {
                    val a = random.nextInt(4, 13)
                    val b = random.nextInt(3, 9)
                    val c = random.nextInt(5, 25)
                    answer = c + a * b
                    expression = "$c + $a × $b = ?"
                    expMn = "Эхлээд үржих үйлдэл: $a × $b = ${a * b}, дараа нь $c + ${a * b} = $answer."
                    expEn = "Multiply first: $a × $b = ${a * b}, then add $c to get $answer."
                }
                2 -> {
                    val a = random.nextInt(12, 26)
                    val b = random.nextInt(4, 14)
                    answer = a * b
                    expression = "$a × $b = ?"
                    expMn = "$a × $b = $answer."
                    expEn = "$a × $b = $answer."
                }
                else -> {
                    val b = random.nextInt(6, 16)
                    val q = random.nextInt(11, 24)
                    val a = b * q
                    answer = q
                    expression = "$a ÷ $b = ?"
                    expMn = "$a-г $b-д хуваахад $q гарна."
                    expEn = "Dividing $a by $b gives $q."
                }
            }

            MathDifficulty.HARD -> when (op) {
                0 -> {
                    val a = random.nextInt(3, 10)
                    val b = random.nextInt(4, 12)
                    val c = random.nextInt(5, 18)
                    val d = random.nextInt(10, 40)
                    answer = (a + b) * c - d
                    expression = "($a + $b) × $c - $d = ?"
                    val sum = a + b
                    expMn = "Хаалт доторх: $a + $b = $sum. Дараа нь $sum × $c = ${sum * c}, эцэст нь ${sum * c} - $d = $answer."
                    expEn = "Parentheses first: $a + $b = $sum, then $sum × $c = ${sum * c}, minus $d = $answer."
                }
                1 -> {
                    val div = random.nextInt(4, 12)
                    val q = random.nextInt(6, 18)
                    val a = div * q
                    val m = random.nextInt(3, 9)
                    val k = random.nextInt(2, 11)
                    answer = q + m * k
                    expression = "$a ÷ $div + $m × $k = ?"
                    expMn = "$a ÷ $div = $q ба $m × $k = ${m * k}. Нийлбэр: $q + ${m * k} = $answer."
                    expEn = "$a ÷ $div = $q and $m × $k = ${m * k}; their sum is $answer."
                }
                2 -> {
                    val a = random.nextInt(22, 48)
                    val b = random.nextInt(12, 29)
                    answer = a * b
                    expression = "$a × $b = ?"
                    expMn = "$a × $b = $answer."
                    expEn = "$a × $b = $answer."
                }
                else -> {
                    val a = random.nextInt(8, 22)
                    val b = random.nextInt(5, 15)
                    val c = random.nextInt(10, 60)
                    answer = a * a - b + c
                    expression = "$a² - $b + $c = ?"
                    expMn = "$a² = ${a * a}. Дараа нь ${a * a} - $b + $c = $answer."
                    expEn = "$a² = ${a * a}, then ${a * a} - $b + $c = $answer."
                }
            }
        }

        return MathQuestion(
            id = "math_ar_${difficulty.id}_$index",
            topic = MathTopic.ARITHMETIC,
            difficulty = difficulty,
            questionMn = "Илэрхийллийн утгыг олно уу:",
            questionEn = "Evaluate the expression:",
            expression = expression,
            options = intOptions(answer, random),
            correctAnswer = answer.toString(),
            explanationMn = expMn,
            explanationEn = expEn
        )
    }

    private fun generateFractionPercentQuestion(
        index: Int,
        difficulty: MathDifficulty,
        random: Random
    ): MathQuestion {
        val kind = index % 3
        return when (difficulty) {
            MathDifficulty.EASY -> when (kind) {
                0 -> {
                    val denom = listOf(4, 5, 7, 8, 9).random(random)
                    val a = random.nextInt(1, denom - 1)
                    val b = random.nextInt(1, denom - a + 1)
                    val num = a + b
                    val ans = "$num/$denom"
                    MathQuestion(
                        id = "math_fr_easy_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "Бутархайг нэмнэ үү:",
                        questionEn = "Add the fractions:",
                        expression = "$a/$denom + $b/$denom = ?",
                        options = fractionOptions(num, denom, random),
                        correctAnswer = ans,
                        explanationMn = "Хуваарь ижил ($denom) тул хүртвэрүүдийг нэмнэ: ($a + $b)/$denom = $ans.",
                        explanationEn = "Keep the common denominator $denom and add numerators: $a + $b = $num -> $ans."
                    )
                }
                1 -> {
                    val pct = listOf(10, 20, 25, 50).random(random)
                    val base = listOf(40, 60, 80, 100, 120, 200).random(random)
                    val ans = (pct * base) / 100
                    MathQuestion(
                        id = "math_fr_easy_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "Тооны хувийг олно уу:",
                        questionEn = "Find the percentage:",
                        expression = "$base-ийн $pct% = ?",
                        options = intOptions(ans, random),
                        correctAnswer = ans.toString(),
                        explanationMn = "$base × $pct ÷ 100 = $ans.",
                        explanationEn = "($pct ÷ 100) × $base = $ans."
                    )
                }
                else -> {
                    val a = random.nextInt(1, 9) * 0.5
                    val b = random.nextInt(1, 9) * 0.5
                    val ans = formatDecimal(a + b)
                    MathQuestion(
                        id = "math_fr_easy_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "Аравтын бутархайг нэмнэ үү:",
                        questionEn = "Add the decimals:",
                        expression = "${formatDecimal(a)} + ${formatDecimal(b)} = ?",
                        options = decimalOptions(a + b, step = 0.5, random = random),
                        correctAnswer = ans,
                        explanationMn = "Аравтын таслалыг давхцуулан нэмэхэд $ans гарна.",
                        explanationEn = "Aligning decimal points gives $ans."
                    )
                }
            }

            MathDifficulty.MEDIUM -> when (kind) {
                0 -> {
                    val pct = listOf(15, 30, 35, 40, 75).random(random)
                    val base = listOf(40, 60, 80, 120, 160, 200).random(random)
                    val ans = (pct * base) / 100
                    MathQuestion(
                        id = "math_fr_med_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "Хувийг тооцоолно уу:",
                        questionEn = "Calculate the percentage:",
                        expression = "$pct% of $base = ?",
                        options = intOptions(ans, random),
                        correctAnswer = ans.toString(),
                        explanationMn = "$pct% = ${pct / 100.0}. ${pct / 100.0} × $base = $ans.",
                        explanationEn = "$pct% of $base is ($pct × $base) ÷ 100 = $ans."
                    )
                }
                1 -> {
                    val pairs = listOf(
                        Triple("1/2 + 1/4", "3/4", listOf("2/6", "1/3", "5/8")),
                        Triple("1/3 + 1/6", "1/2", listOf("2/9", "1/4", "2/3")),
                        Triple("3/4 - 1/2", "1/4", listOf("2/2", "1/3", "3/8")),
                        Triple("2/3 - 1/6", "1/2", listOf("1/3", "1/6", "3/5"))
                    )
                    val picked = pairs.random(random)
                    MathQuestion(
                        id = "math_fr_med_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "Ижил хуваарьт оруулж бодно уу:",
                        questionEn = "Simplify and solve:",
                        expression = "${picked.first} = ?",
                        options = (listOf(picked.second) + picked.third).distinct().shuffled(random),
                        correctAnswer = picked.second,
                        explanationMn = "Ижил хуваарьт оруулж хураахад зөв хариу нь ${picked.second} болно.",
                        explanationEn = "Finding a common denominator and reducing gives ${picked.second}."
                    )
                }
                else -> {
                    val price = listOf(100, 120, 150, 200, 250).random(random)
                    val discount = listOf(10, 20, 30, 40).random(random)
                    val finalPrice = price - (price * discount) / 100
                    MathQuestion(
                        id = "math_fr_med_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "${price}₮ үнэтэй бараа $discount% хямдарвал хэд болох вэ?",
                        questionEn = "A $price item has a $discount% discount. Final price?",
                        expression = "$price - $discount% = ?",
                        options = intOptions(finalPrice, random),
                        correctAnswer = finalPrice.toString(),
                        explanationMn = "$discount% нь ${(price * discount) / 100}. Тиймээс $price - ${(price * discount) / 100} = $finalPrice.",
                        explanationEn = "Discount is ${(price * discount) / 100}. Final price is $price - ${(price * discount) / 100} = $finalPrice."
                    )
                }
            }

            MathDifficulty.HARD -> when (kind) {
                0 -> {
                    val part = listOf(18, 24, 30, 36, 45).random(random)
                    val pct = listOf(20, 25, 30, 50, 75).random(random)
                    // Ensure exact integer whole
                    val whole = if ((part * 100) % pct == 0) (part * 100) / pct else 120
                    val cleanPart = (whole * pct) / 100
                    MathQuestion(
                        id = "math_fr_hard_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "Бүхэл тоог олно уу:",
                        questionEn = "Find the original whole number:",
                        expression = "$pct% нь $cleanPart бол бүхэл тоо = ?",
                        options = intOptions(whole, random),
                        correctAnswer = whole.toString(),
                        explanationMn = "$cleanPart ÷ ($pct / 100) = ($cleanPart × 100) ÷ $pct = $whole.",
                        explanationEn = "Divide part by percent: ($cleanPart × 100) ÷ $pct = $whole."
                    )
                }
                1 -> {
                    val a = random.nextInt(1, 6) * 0.25
                    val b = random.nextInt(2, 6)
                    val ans = formatDecimal(a * b)
                    MathQuestion(
                        id = "math_fr_hard_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "Аравтын бутархайг үржүүлнэ үү:",
                        questionEn = "Multiply:",
                        expression = "${formatDecimal(a)} × $b = ?",
                        options = decimalOptions(a * b, step = 0.25, random = random),
                        correctAnswer = ans,
                        explanationMn = "${formatDecimal(a)} × $b = $ans.",
                        explanationEn = "${formatDecimal(a)} × $b = $ans."
                    )
                }
                else -> {
                    val start = listOf(80, 100, 120, 200).random(random)
                    val inc = listOf(25, 50).random(random)
                    val dec = 20
                    val afterInc = start + (start * inc) / 100
                    val finalVal = afterInc - (afterInc * dec) / 100
                    MathQuestion(
                        id = "math_fr_hard_$index",
                        topic = MathTopic.FRACTIONS,
                        difficulty = difficulty,
                        questionMn = "$start тоог эхлээд $inc% өсгөөд, дараа нь $dec% бууруулбал хэд болох вэ?",
                        questionEn = "Increase $start by $inc%, then decrease by $dec%:",
                        expression = "$start → +$inc% → -$dec% = ?",
                        options = intOptions(finalVal, random),
                        correctAnswer = finalVal.toString(),
                        explanationMn = "$start + $inc% = $afterInc. Дараа нь $afterInc-ийн 20% буюу ${afterInc * dec / 100}-г хасвал $finalVal.",
                        explanationEn = "First $start + $inc% = $afterInc; then $afterInc minus $dec% = $finalVal."
                    )
                }
            }
        }
    }

    private fun generateAlgebraQuestion(
        index: Int,
        difficulty: MathDifficulty,
        random: Random
    ): MathQuestion {
        val kind = index % 3
        return when (difficulty) {
            MathDifficulty.EASY -> when (kind) {
                0 -> {
                    val x = random.nextInt(3, 19)
                    val b = random.nextInt(4, 22)
                    val c = x + b
                    MathQuestion(
                        id = "math_alg_easy_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "x-ийн утгыг олно уу:",
                        questionEn = "Solve for x:",
                        expression = "x + $b = $c",
                        options = intOptions(x, random),
                        correctAnswer = x.toString(),
                        explanationMn = "x = $c - $b = $x.",
                        explanationEn = "Subtract $b from both sides: x = $c - $b = $x."
                    )
                }
                1 -> {
                    val a = random.nextInt(2, 9)
                    val x = random.nextInt(2, 12)
                    val c = a * x
                    MathQuestion(
                        id = "math_alg_easy_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "x-ийн утгыг олно уу:",
                        questionEn = "Solve for x:",
                        expression = "${a}x = $c",
                        options = intOptions(x, random),
                        correctAnswer = x.toString(),
                        explanationMn = "Хоёр талыг $a-д хуваавал x = $c ÷ $a = $x.",
                        explanationEn = "Divide both sides by $a: x = $c ÷ $a = $x."
                    )
                }
                else -> {
                    val n = random.nextInt(3, 13)
                    val sq = n * n
                    MathQuestion(
                        id = "math_alg_easy_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "Квадрат зэргийг олно уу:",
                        questionEn = "Evaluate the square:",
                        expression = "$n² = ?",
                        options = intOptions(sq, random),
                        correctAnswer = sq.toString(),
                        explanationMn = "$n² = $n × $n = $sq.",
                        explanationEn = "$n² = $n × $n = $sq."
                    )
                }
            }

            MathDifficulty.MEDIUM -> when (kind) {
                0 -> {
                    val a = random.nextInt(2, 7)
                    val x = random.nextInt(2, 12)
                    val b = random.nextInt(3, 15)
                    val c = a * x + b
                    MathQuestion(
                        id = "math_alg_med_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "Тэгшитгэлийг бодно уу (x = ?):",
                        questionEn = "Solve the equation for x:",
                        expression = "${a}x + $b = $c",
                        options = intOptions(x, random),
                        correctAnswer = x.toString(),
                        explanationMn = "${a}x = $c - $b = ${c - b}, тиймээс x = ${c - b} ÷ $a = $x.",
                        explanationEn = "${a}x = $c - $b = ${c - b}, so x = ${c - b} ÷ $a = $x."
                    )
                }
                1 -> {
                    val root = random.nextInt(5, 16)
                    val add = random.nextInt(2, 15)
                    val ans = root + add
                    MathQuestion(
                        id = "math_alg_med_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "Илэрхийллийг бодно уу:",
                        questionEn = "Evaluate the expression:",
                        expression = "√${root * root} + $add = ?",
                        options = intOptions(ans, random),
                        correctAnswer = ans.toString(),
                        explanationMn = "√${root * root} = $root. Тиймээс $root + $add = $ans.",
                        explanationEn = "√${root * root} = $root, so $root + $add = $ans."
                    )
                }
                else -> {
                    val a = random.nextInt(3, 8)
                    val x = random.nextInt(4, 14)
                    val b = random.nextInt(2, 12)
                    val c = a * x - b
                    MathQuestion(
                        id = "math_alg_med_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "x-ийн утгыг олно уу:",
                        questionEn = "Find x:",
                        expression = "${a}x - $b = $c",
                        options = intOptions(x, random),
                        correctAnswer = x.toString(),
                        explanationMn = "${a}x = $c + $b = ${c + b} → x = $x.",
                        explanationEn = "${a}x = $c + $b = ${c + b}, dividing by $a gives x = $x."
                    )
                }
            }

            MathDifficulty.HARD -> when (kind) {
                0 -> {
                    val a = random.nextInt(2, 6)
                    val b = random.nextInt(2, 7)
                    val x = random.nextInt(4, 15)
                    val rhs = a * (x - b)
                    MathQuestion(
                        id = "math_alg_hard_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "x-ийн утгыг олно уу:",
                        questionEn = "Solve for x:",
                        expression = "$a(x - $b) = $rhs",
                        options = intOptions(x, random),
                        correctAnswer = x.toString(),
                        explanationMn = "Хоёр талыг $a-д хуваавал x - $b = ${x - b}, тиймээс x = ${x - b} + $b = $x.",
                        explanationEn = "Divide both sides by $a to get x - $b = ${x - b}, so x = $x."
                    )
                }
                1 -> {
                    val x = random.nextInt(3, 12)
                    val a = random.nextInt(4, 9)
                    val b = random.nextInt(1, 4)
                    val c = (a - b) * x
                    MathQuestion(
                        id = "math_alg_hard_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "x-ийн утгыг олно уу:",
                        questionEn = "Solve for x:",
                        expression = "${a}x = ${b}x + $c",
                        options = intOptions(x, random),
                        correctAnswer = x.toString(),
                        explanationMn = "${a}x - ${b}x = $c → ${a - b}x = $c → x = $x.",
                        explanationEn = "Subtract ${b}x from both sides: ${a - b}x = $c, so x = $x."
                    )
                }
                else -> {
                    val x = random.nextInt(3, 11)
                    val k = random.nextInt(5, 25)
                    val total = x * x + k
                    MathQuestion(
                        id = "math_alg_hard_$index",
                        topic = MathTopic.ALGEBRA,
                        difficulty = difficulty,
                        questionMn = "Эерэг x-ийн утгыг олно уу (x > 0):",
                        questionEn = "Find positive x (x > 0):",
                        expression = "x² + $k = $total",
                        options = intOptions(x, random),
                        correctAnswer = x.toString(),
                        explanationMn = "x² = $total - $k = ${x * x}, тиймээс эерэг язгуур нь x = $x.",
                        explanationEn = "x² = $total - $k = ${x * x}, so the positive root is x = $x."
                    )
                }
            }
        }
    }

    private fun generateGeometryQuestion(
        index: Int,
        difficulty: MathDifficulty,
        random: Random
    ): MathQuestion {
        val kind = index % 3
        return when (difficulty) {
            MathDifficulty.EASY -> when (kind) {
                0 -> {
                    val a = random.nextInt(4, 15)
                    val b = random.nextInt(3, 11)
                    val area = a * b
                    MathQuestion(
                        id = "math_geo_easy_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Тэгш өнцөгтийн талбайг олно уу:",
                        questionEn = "Find the area of the rectangle:",
                        expression = "a = $a см, b = $b см  →  S = ?",
                        options = intOptions(area, random),
                        correctAnswer = area.toString(),
                        explanationMn = "Талбай S = a × b = $a × $b = $area см².",
                        explanationEn = "Area S = a × b = $a × $b = $area."
                    )
                }
                1 -> {
                    val a = random.nextInt(4, 16)
                    val b = random.nextInt(3, 12)
                    val p = 2 * (a + b)
                    MathQuestion(
                        id = "math_geo_easy_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Тэгш өнцөгтийн периметрийг олно уу:",
                        questionEn = "Find the perimeter of the rectangle:",
                        expression = "a = $a см, b = $b см  →  P = ?",
                        options = intOptions(p, random),
                        correctAnswer = p.toString(),
                        explanationMn = "Периметр P = 2 × ($a + $b) = 2 × ${a + b} = $p см.",
                        explanationEn = "Perimeter P = 2 × ($a + $b) = $p."
                    )
                }
                else -> {
                    val a1 = random.nextInt(35, 75)
                    val a2 = random.nextInt(40, 75)
                    val a3 = 180 - a1 - a2
                    MathQuestion(
                        id = "math_geo_easy_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Гурвалжны гурав дахь өнцгийг олно уу:",
                        questionEn = "Find the missing angle of the triangle:",
                        expression = "∠A = $a1°, ∠B = $a2°, ∠C = ?",
                        options = intOptions(a3, random).map { "$it°" },
                        correctAnswer = "$a3°",
                        explanationMn = "Гурвалжны 3 өнцгийн нийлбэр 180° тул 180° - $a1° - $a2° = $a3°.",
                        explanationEn = "Triangle angles sum to 180°: 180° - $a1° - $a2° = $a3°."
                    )
                }
            }

            MathDifficulty.MEDIUM -> when (kind) {
                0 -> {
                    val base = random.nextInt(4, 12) * 2
                    val h = random.nextInt(3, 12)
                    val area = (base * h) / 2
                    MathQuestion(
                        id = "math_geo_med_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Гурвалжны талбайг олно уу:",
                        questionEn = "Find the area of the triangle:",
                        expression = "суурь a = $base, өндөр h = $h  →  S = ?",
                        options = intOptions(area, random),
                        correctAnswer = area.toString(),
                        explanationMn = "S = (a × h) ÷ 2 = ($base × $h) ÷ 2 = $area.",
                        explanationEn = "Area = (base × height) ÷ 2 = ($base × $h) ÷ 2 = $area."
                    )
                }
                1 -> {
                    val s = random.nextInt(5, 19)
                    val area = s * s
                    MathQuestion(
                        id = "math_geo_med_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Периметр нь ${4 * s} см квадратын талбай хэд вэ?",
                        questionEn = "A square has perimeter ${4 * s}. What is its area?",
                        expression = "P = ${4 * s} см  →  S = ?",
                        options = intOptions(area, random),
                        correctAnswer = area.toString(),
                        explanationMn = "Нэг тал нь ${4 * s} ÷ 4 = $s см, тиймээс талбай S = $s × $s = $area см².",
                        explanationEn = "Each side is ${4 * s} ÷ 4 = $s, so area = $s² = $area."
                    )
                }
                else -> {
                    val triples = listOf(Triple(3, 4, 5), Triple(6, 8, 10), Triple(5, 12, 13))
                    val t = triples.random(random)
                    MathQuestion(
                        id = "math_geo_med_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Тэгш өнцөгт гурвалжны гипотенуз (c)-г олно уу:",
                        questionEn = "Find the hypotenuse c of the right triangle:",
                        expression = "a = ${t.first}, b = ${t.second}  →  c = ?",
                        options = intOptions(t.third, random),
                        correctAnswer = t.third.toString(),
                        explanationMn = "Пифагорын теорем: ${t.first}² + ${t.second}² = ${t.first * t.first + t.second * t.second} = ${t.third}² → c = ${t.third}.",
                        explanationEn = "Pythagoras: ${t.first}² + ${t.second}² = ${t.third}², so c = ${t.third}."
                    )
                }
            }

            MathDifficulty.HARD -> when (kind) {
                0 -> {
                    val triples = listOf(Triple(8, 15, 17), Triple(9, 12, 15), Triple(7, 24, 25))
                    val t = triples.random(random)
                    MathQuestion(
                        id = "math_geo_hard_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Гипотенуз c = ${t.third}, нэг катет a = ${t.first} бол нөгөө катет b = ?",
                        questionEn = "Right triangle with hypotenuse c = ${t.third} and leg a = ${t.first}. Find leg b:",
                        expression = "a = ${t.first}, c = ${t.third}  →  b = ?",
                        options = intOptions(t.second, random),
                        correctAnswer = t.second.toString(),
                        explanationMn = "b² = c² - a² = ${t.third * t.third} - ${t.first * t.first} = ${t.second * t.second} → b = ${t.second}.",
                        explanationEn = "b² = ${t.third}² - ${t.first}² = ${t.second * t.second}, so b = ${t.second}."
                    )
                }
                1 -> {
                    val r = listOf(2, 5, 10).random(random)
                    val area = 3.14 * r * r
                    val ans = formatDecimal(area)
                    MathQuestion(
                        id = "math_geo_hard_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "π ≈ 3.14 гэж тооцоод радиус r = $r тойргийн талбайг олно уу:",
                        questionEn = "Using π ≈ 3.14, find the area of a circle with radius r = $r:",
                        expression = "r = $r, π ≈ 3.14  →  S = πr² = ?",
                        options = decimalOptions(area, step = 6.28, random = random),
                        correctAnswer = ans,
                        explanationMn = "S = 3.14 × $r² = 3.14 × ${r * r} = $ans.",
                        explanationEn = "Area = 3.14 × $r² = 3.14 × ${r * r} = $ans."
                    )
                }
                else -> {
                    val l = random.nextInt(4, 9)
                    val w = random.nextInt(3, 7)
                    val h = random.nextInt(2, 6)
                    val volume = l * w * h
                    MathQuestion(
                        id = "math_geo_hard_$index",
                        topic = MathTopic.GEOMETRY,
                        difficulty = difficulty,
                        questionMn = "Тэгш өнцөгт параллелепипедийн эзлэхүүнийг олно уу:",
                        questionEn = "Find the volume of the rectangular prism:",
                        expression = "a = $l, b = $w, c = $h  →  V = ?",
                        options = intOptions(volume, random),
                        correctAnswer = volume.toString(),
                        explanationMn = "Эзлэхүүн V = a × b × c = $l × $w × $h = $volume.",
                        explanationEn = "Volume V = $l × $w × $h = $volume."
                    )
                }
            }
        }
    }

    private fun intOptions(correct: Int, random: Random): List<String> {
        val values = linkedSetOf(correct)
        val candidates = listOf(
            correct + 2,
            correct - 2,
            correct + 4,
            correct - 4,
            correct + 6,
            correct + 10,
            correct - 10,
            correct + 1,
            correct - 1
        ).filter { it >= 0 || correct < 0 }

        for (c in candidates.shuffled(random)) {
            if (values.size >= 4) break
            values.add(c)
        }
        var step = 3
        while (values.size < 4) {
            values.add(correct + step)
            step += 3
        }
        return values.map { it.toString() }.shuffled(random)
    }

    private fun fractionOptions(num: Int, denom: Int, random: Random): List<String> {
        val set = linkedSetOf("$num/$denom")
        val deltas = listOf(-1, 1, 2, -2)
        for (d in deltas.shuffled(random)) {
            if (set.size >= 4) break
            val candidateNum = (num + d).coerceAtLeast(1)
            set.add("$candidateNum/$denom")
        }
        if (set.size < 4) set.add("$num/${denom + 1}")
        if (set.size < 4) set.add("${num + 1}/${denom + 2}")
        return set.take(4).shuffled(random)
    }

    private fun decimalOptions(correct: Double, step: Double, random: Random): List<String> {
        val set = linkedSetOf(formatDecimal(correct))
        val multipliers = listOf(-2, -1, 1, 2, 3, -3).shuffled(random)
        for (m in multipliers) {
            if (set.size >= 4) break
            val candidate = correct + m * step
            if (candidate >= 0.0 && abs(candidate - correct) > 0.001) {
                set.add(formatDecimal(candidate))
            }
        }
        var extra = 1
        while (set.size < 4) {
            set.add(formatDecimal(correct + extra * (step + 0.5)))
            extra++
        }
        return set.toList().shuffled(random)
    }

    private fun formatDecimal(value: Double): String {
        val rounded = kotlin.math.round(value * 100.0) / 100.0
        return if (abs(rounded - rounded.toLong().toDouble()) < 0.0001) {
            rounded.toLong().toString()
        } else {
            rounded.toString().trimEnd('0').trimEnd('.')
        }
    }
}

/**
 * MIT License
 *
 * Copyright (c) [2022 - Present] Stɑrry Shivɑm
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.starry.greenstash.database.goal

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

object MonthlyCheckIn {
    val southAfricanZone: ZoneId = ZoneId.of("Africa/Johannesburg")

    fun monthKey(date: LocalDate): String = YearMonth.from(date).toString()

    fun dueDate(day: Int, month: YearMonth): LocalDate? {
        if (day !in 1..31) return null
        return month.atDay(day.coerceAtMost(month.lengthOfMonth()))
    }

    fun isDue(day: Int, checkedMonth: String, today: LocalDate): Boolean {
        if (day !in 1..31 || checkedMonth == monthKey(today)) return false
        return dueDate(day, YearMonth.from(today))?.let { !today.isBefore(it) } ?: false
    }
}

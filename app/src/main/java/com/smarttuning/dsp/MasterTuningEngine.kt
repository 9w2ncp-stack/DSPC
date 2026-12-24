package com.smarttuning.dsp
import kotlin.math.abs
/** Combined 8-channel tuning advisor. No hardware writes. */
object MasterTuningEngine {
 fun analyze(spectrum:List<Float>,distancesCm:List<Float>,roles:List<String>,positions:List<String>,crossoverName:String,hpf:Int?,lpf:Int?,slope:Int,phaseChecks:List<String>):String {
  val out=mutableListOf("MASTER TUNING REPORT","Status: CADANGAN MANUAL • bukan konfigurasi DSP aktif")
  if(spectrum.size==64 && spectrum.any { it.isFinite() && it>0f }) {
   val eq=AutoEqEngine.suggest(spectrum,"Flat",1f)
   out += "EQ: cadangan 31-band tersedia, had ±3 dB."
   out += "Band perubahan terbesar: "+eq.withIndex().sortedByDescending { abs(it.value) }.take(5).joinToString { "B${it.index+1} ${if(it.value>=0) "+" else ""}${"%.1f".format(it.value)} dB" }
  } else out += "EQ: tiada data RTA sah. Jalankan RTA dahulu."
  if(distancesCm.size==8 && distancesCm.all { it.isFinite() && it>=0f } && distancesCm.any { it>0f }) {
   val d=TimeAlignmentEngine.calculate(distancesCm); out += "TIME ALIGNMENT: "+d.mapIndexed { i,v -> "CH${i+1} ${"%.2f".format(v)} ms" }.joinToString(" | ")
  } else out += "TIME ALIGNMENT: lengkapkan jarak 8 channel (cm)."
  val x=CrossoverEngine.calculate(hpf,lpf,slope)
  out += if(x.valid) "CROSSOVER ($crossoverName): HPF ${x.hpf} Hz, LPF ${x.lpf} Hz, slope $slope dB/oct — sah." else "CROSSOVER: ${x.message}"
  out += "SPEAKER SETUP: ${roles.count { it.isNotBlank() && it!="Tidak ditetapkan" }}/8 peranan; ${positions.count { it.isNotBlank() && it!="Belum ditetapkan" }}/8 lokasi."
  out += "PHASE: ${phaseChecks.count { it.startsWith("Lulus") }}/8 keputusan ujian manual."
  out += "Phase akustik sebenar memerlukan pengukuran rujukan masa/dua saluran; RTA mono telefon tidak mencukupi."
  out += "Semak cadangan dan sahkan melalui pengukuran serta pendengaran sebelum tetapan dimasukkan secara manual."
  return out.joinToString("\n")
 }
}
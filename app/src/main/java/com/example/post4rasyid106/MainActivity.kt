package com.example.post4rasyid106

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.example.post4rasyid106.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DatabaseWargaNegara
    private lateinit var dao: WargaNegaraDao
    private lateinit var appExecutors: AppExecutor
    private lateinit var listAdapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        db = DatabaseWargaNegara.getDatabase(applicationContext)
        dao = db.wargaNegaraDao()

        val statusOptions = listOf("Belum Menikah", "Menikah", "Cerai")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.apply {
            spinnerStatus.adapter = spinnerAdapter
            listAdapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, ArrayList())
            lvWarga.adapter = listAdapter

            dao.getAllWarga().observe(this@MainActivity, Observer { list ->
                val display = list.mapIndexed { idx, it ->
                    val jenis = it.jenisKelamin ?: "-"
                    val status = it.statusPernikahan ?: "-"
                    "${idx + 1}. ${it.nama ?: "-"} ($jenis) - $status\n" +
                            "NIK: ${it.nik ?: "-"}\n" +
                            "Alamat: RT ${it.rt ?: "-"} / RW ${it.rw ?: "-"}, ${it.desa ?: "-"}, ${it.kecamatan ?: "-"}, ${it.kabupaten ?: "-"}"
                }
                listAdapter.clear()
                listAdapter.addAll(display)
                listAdapter.notifyDataSetChanged()
            })

            btnSimpan.setOnClickListener {
                val nama = etNama.text.toString().trim()
                val nik = etNik.text.toString().trim()
                val kabupaten = etKabupaten.text.toString().trim()
                val kecamatan = etKecamatan.text.toString().trim()
                val desa = etDesa.text.toString().trim()
                val rt = etRt.text.toString().trim()
                val rw = etRw.text.toString().trim()
                val jenisKelamin = when (rgJenis.checkedRadioButtonId) {
                    rbLaki.id -> "Laki-Laki"
                    rbPerempuan.id -> "Perempuan"
                    else -> ""
                }
                val status = spinnerStatus.selectedItem?.toString() ?: ""

                if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty()
                    || desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || jenisKelamin.isEmpty() || status.isEmpty()
                ) {
                    Toast.makeText(this@MainActivity, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (!nik.all { it.isDigit() } || !rt.all { it.isDigit() } || !rw.all { it.isDigit() }) {
                    Toast.makeText(this@MainActivity, "NIK, RT, dan RW harus berupa angka!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val warga = WargaNegara(
                    id = 0,
                    nama = nama,
                    nik = nik,
                    kabupaten = kabupaten,
                    kecamatan = kecamatan,
                    desa = desa,
                    rt = rt,
                    rw = rw,
                    jenisKelamin = jenisKelamin,
                    statusPernikahan = status
                )

                appExecutors.diskIO.execute {
                    dao.insert(warga)
                    appExecutors.mainThread.execute {
                        Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        clearForm()
                    }
                }
            }

            btnReset.setOnClickListener {
                appExecutors.diskIO.execute {
                    dao.deleteAll()
                    appExecutors.mainThread.execute {
                        Toast.makeText(this@MainActivity, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun clearForm() = binding.apply{
        etNama.text?.clear()
        etNik.text?.clear()
        etKabupaten.text?.clear()
        etKecamatan.text?.clear()
        etDesa.text?.clear()
        etRt.text?.clear()
        rgJenis.clearCheck()
        spinnerStatus.setSelection(0)
    }


}

package com.aarogyam7r.test.utils

import android.content.Context
import android.graphics.Color
import android.print.PrintAttributes
import android.text.Layout
import com.aarogyam7r.test.models.cards.Card
import com.wwdablu.soumya.simplypdf.SimplyPdf
import com.wwdablu.soumya.simplypdf.composers.properties.TableProperties
import com.wwdablu.soumya.simplypdf.composers.properties.TextProperties
import com.wwdablu.soumya.simplypdf.composers.properties.cell.Cell
import com.wwdablu.soumya.simplypdf.composers.properties.cell.TextCell
import com.wwdablu.soumya.simplypdf.document.DocumentInfo
import com.wwdablu.soumya.simplypdf.document.Margin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.LinkedList

class PdfHelper2 {
    companion object {
        private const val COMPANY_NAME = "7Rogyam Healthcare (P) Ltd"
        private const val CIN_NO = "UB5320MP2023PTC06"
        private const val COMPANY_ADDRESS = "Gx. 14. Varun Nagar, Kolar Road, Bhopal, 462042"

        private const val FOOTER_MSG_1_BODY_1 =
            "अधिक जानकारी के लिए QR Code स्कैन करें या कॉल करें हमारी हेल्पलाइन नंबर "
        private const val FOOTER_MSG_1_BODY_2 = "011-69290540"
        private const val FOOTER_MSG_1_BODY_3 = " पर ।"
        private const val FOOTER_MSG_3 = "Thank you for your trust."
        private const val FOOTER_MSG_2 = "www.7Rogyam.com"

        private const val PAGE_WIDTH = 144

        private const val DEFAULT_FONT_SIZE = 14
        private const val MEMBER_FONT_SIZE = 7.5F
        private const val DEFAULT_DIVIDER_WIDTH = 0.2F

        fun printReceipt(context: Context, card: Card) {
            val outputFile = File(
                context.getExternalFilesDir("Receipts"),
                System.currentTimeMillis().toString() + "_7Rogyam.pdf"
            )

            val pdfDocument = SimplyPdf.with(context, outputFile)
                .colorMode(DocumentInfo.ColorMode.COLOR)
                .paperSize(PrintAttributes.MediaSize.ISO_A4)
                .firstPageBackgroundColor(Color.WHITE)
                .margin(Margin(0u, 50u, 0u, 0u))
                .paperOrientation(DocumentInfo.Orientation.PORTRAIT)
                .build()

//            pdfDocument.text.write(
//                FOOTER_MSG_1_BODY_1,
//                pageWidth = PAGE_WIDTH,
//                properties = TextProperties().apply {
//                    textSize = DEFAULT_FONT_SIZE
//                    alignment = Layout.Alignment.ALIGN_CENTER
//                }
//            )

            val cellList = LinkedList<LinkedList<Cell>>().apply {
                add(LinkedList<Cell>().apply {
                    createText(COMPANY_NAME)
                })

                add(LinkedList<Cell>().apply {
                    createText(CIN_NO)
                })

                add(LinkedList<Cell>().apply {
                    createText(COMPANY_ADDRESS)
                })
            }

            pdfDocument.table.draw(cellList,
                TableProperties().apply {
                    drawBorder = true
                    borderWidth = 3
                    borderColor = "#000000"
                }
            )

            CoroutineScope(Dispatchers.Main).launch {
                pdfDocument.finish()
                PrintHelper.openPrinterScreen(context, outputFile)
            }
        }

        private fun createText(text: String, fontSize: Int = DEFAULT_FONT_SIZE): TextCell {
            return TextCell(text, TextProperties().apply {
                textSize = fontSize
                alignment = Layout.Alignment.ALIGN_CENTER
            }, Cell.MATCH_PARENT)
        }

        private fun createBoldText(text: String, fontSize: Int = DEFAULT_FONT_SIZE): TextCell {
            return TextCell(text, TextProperties().apply {
                textSize = fontSize
                alignment = Layout.Alignment.ALIGN_CENTER
            }, PAGE_WIDTH)
        }
    }
}
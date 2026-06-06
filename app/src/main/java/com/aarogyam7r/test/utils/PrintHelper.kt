package com.aarogyam7r.test.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.aarogyam7r.test.BuildConfig
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.models.cards.Card
import com.itextpdf.io.font.PdfEncodings
import com.itextpdf.io.image.ImageData
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.io.image.ImageType
import com.itextpdf.kernel.font.PdfFont
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import com.itextpdf.kernel.geom.Rectangle
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine
import com.itextpdf.layout.Document
import com.itextpdf.layout.borders.Border
import com.itextpdf.layout.element.Cell
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.LineSeparator
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.element.Text
import com.itextpdf.layout.layout.LayoutArea
import com.itextpdf.layout.layout.LayoutContext
import com.itextpdf.layout.properties.HorizontalAlignment
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.renderer.IRenderer
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

class PrintHelper {

    companion object {
        private const val COMPANY_NAME = "7Rogyam Healthcare (P) Ltd"
        private const val CIN_NO = "UB5320MP2023PTC06"
        private const val COMPANY_ADDRESS = "Gx. 14. Varun Nagar, Kolar Road, Bhopal, 462042"

        private const val FOOTER_MSG_1_BODY_1 = "अधिक जानकारी के लिए QR Code स्कैन करें या कॉल करें हमारी हेल्पलाइन नंबर "
        private const val FOOTER_MSG_1_BODY_2 = "011-69290540"
        private const val FOOTER_MSG_1_BODY_3 = " पर ।"
        private const val FOOTER_MSG_3 = "Thank you for your trust."
        private const val FOOTER_MSG_2 = "www.7Rogyam.com"

        private const val PAGE_WIDTH = 144F

        private const val DEFAULT_FONT_SIZE = 6.5F
        private const val MEMBER_FONT_SIZE = 7.5F
        private const val DEFAULT_DIVIDER_WIDTH = 0.2F

        fun printReceipt(context: Context, card: Card) {
            val outputFile = File(
                context.getExternalFilesDir("Receipts"),
                System.currentTimeMillis().toString() + "_7Rogyam.pdf"
            )
            val writer = PdfWriter(outputFile)
            val pdfDocument = PdfDocument(writer)
            var document = Document(pdfDocument, PageSize(PAGE_WIDTH, 5000F))

            val companyName = createBoldText(COMPANY_NAME, DEFAULT_FONT_SIZE + 1.5F)
            val cinNo = createText("CIN: $CIN_NO", DEFAULT_FONT_SIZE + 0.5F)
            val companyAddress = createText(COMPANY_ADDRESS, DEFAULT_FONT_SIZE - 0.8F)

            val invoiceNoBody1 = createText("Invoice #: ")
            val invoiceNoBody2 =
                createBoldText(String.format("%s/%s", UserDetails.getTlId(), card.s_no))

            val dateBody1 = createText("Date: ")
            val dateBody2 = createBoldText(
                String.format(
                    "%s, %s",
                    getFormattedDate(card.created_at),
                    Common.get24hTimeFromMillis(card.created_at)
                )
            )

            val volunteer = createText(String.format("Volunteer: ${UserDetails.getName()}"), DEFAULT_FONT_SIZE + 0.5F)
            val deliveryDate: Text? = if (card.delivery_date.isNullOrBlank()) {
                null
            } else {
                createText(card.delivery_date.toString(), DEFAULT_FONT_SIZE + 0.5F)
            }
            val plan = createText(
                String.format(
                    "Plan: %s-%s %s",
                    card.card_type,
                    card.plan_validity?.value.toString() + " " + card.plan_validity?.type,
                    Constants.CURRENCY_SYMBOL + card.total_price_after_discount
                )
            )
            val membersTitle = createText("Member(s)")

            var member1: Text? = null
            var member2: Text? = null
            var member3: Text? = null
            var member4: Text? = null
            var member5: Text? = null

            if (card.card_type == Constants.CARD_TYPE_FAMILY) {
                card.family_members?.let {
                    for (i in it.indices) {
                        val member = it[i]
                        val name = member.name
                        val gender = member.gender.first().uppercase()
                        val age = Common.calculateAge(member.birth_year.toInt())
                        when (i) {
                            0 -> {
                                member2 =
                                    createText(String.format("2. %s %s/%s", name, gender, age), MEMBER_FONT_SIZE)
                            }

                            1 -> {
                                member3 =
                                    createText(String.format("3. %s %s/%s", name, gender, age), MEMBER_FONT_SIZE)
                            }

                            2 -> {
                                member4 =
                                    createText(String.format("4. %s %s/%s", name, gender, age), MEMBER_FONT_SIZE)
                            }

                            3 -> {
                                member5 =
                                    createText(String.format("5. %s %s/%s", name, gender, age), MEMBER_FONT_SIZE)
                            }
                        }
                    }
                }
            }

            val primaryMemberFormat = if (card.card_type == Constants.CARD_TYPE_FAMILY) {
                "1. %s %s/%s"
            } else {
                "%s %s/%s"
            }

            val name = card.name
            val gender = if (card.gender.isNotBlank()) card.gender.first().uppercase() else "NA"
            val age =
                if (card.birth_year.isNotBlank()) Common.calculateAge(card.birth_year.toInt()) else 0
            member1 = createText(String.format(primaryMemberFormat, name, gender, age), MEMBER_FONT_SIZE)

            val userMobNoBody1 = createText("Mob No.: ")
            val userMobNoBody2 = createText(card.phone, DEFAULT_FONT_SIZE - 0.5F)

            val table1 = Table(1)
            table1.setHorizontalAlignment(HorizontalAlignment.CENTER)
            table1.useAllAvailableWidth()

            table1.addCell(createCenterCell(companyName, null, 30F))
            table1.addCell(createCenterCell(cinNo))
            table1.addCell(createCenterCell(companyAddress))

            table1.addCell(createHorizontalDivider())

            table1.addCell(createCenterCell(dateBody1, dateBody2))
            table1.addCell(createCenterCell(invoiceNoBody1, invoiceNoBody2))
            table1.addCell(createCenterCell(volunteer))
            deliveryDate?.let { table1.addCell(createCenterCell(it)) }

            table1.addCell(createHorizontalDivider(DEFAULT_DIVIDER_WIDTH, 15F, 15F))

            table1.addCell(createCenterCell(plan, null))
            table1.addCell(createCenterCell(membersTitle, null))

            member1.let { table1.addCell(createCenterCell(it, null)) }
            member2?.let { table1.addCell(createCenterCell(it)) }
            member3?.let { table1.addCell(createCenterCell(it)) }
            member4?.let { table1.addCell(createCenterCell(it)) }
            member5?.let { table1.addCell(createCenterCell(it)) }

            table1.addCell(createCenterCell(userMobNoBody1, userMobNoBody2))

            table1.addCell(
                createPricingCell(
                    card.total_price_after_discount.toString(),
                    card.received_amount.toString(), card.remaining_amount.toString()
                )
            )

            table1.addCell(createCenterCell(createText("Pay Online to get 5% Discount.", DEFAULT_FONT_SIZE - 0.5F)))

            val ims: InputStream = context.assets.open("img/print_qr_code.jpg")

            val image = Image(ImageDataFactory.create(ims.readBytes()))
            image.setHeight(65F)
            image.setWidth(65F)
            ims.close()

            table1.addCell(createImageCell(image))
            table1.addCell(createMobileNoCell())
            table1.addCell(createCenterCell(createText(FOOTER_MSG_2)))
            table1.addCell(createCenterCell(createText(FOOTER_MSG_3)))

            val necessaryWidth = PAGE_WIDTH
            val tableRenderer: IRenderer =
                table1.createRendererSubTree().setParent(document.renderer)
            val tableLayoutResult =
                tableRenderer.layout(LayoutContext(LayoutArea(0, Rectangle(necessaryWidth, 5000f))))
            val tableHeightTotal = tableLayoutResult.occupiedArea.bBox.height

            document = Document(pdfDocument, PageSize(PAGE_WIDTH, tableHeightTotal + 30))
            document.setMargins(0F, 0F, 0F, 0F)
            document.add(table1)
            document.close()
//            openPdfFile(context, outputFile)
            openPrinterScreen(context, outputFile)
        }

        fun printIdCard(context: Context, bitmap: Bitmap, imagePath: String, outputPath: String) {
            val outputFile = File(
                outputPath
            )
            val writer = PdfWriter(outputFile)
            val pdfDocument = PdfDocument(writer)
            val document = Document(pdfDocument, PageSize(bitmap.width.toFloat(), bitmap.height.toFloat()))

            val image = Image(ImageDataFactory.create(imagePath))
            image.setHeight(bitmap.height.toFloat())
            image.setWidth(bitmap.width.toFloat())

            document.add(image)
            document.close()
            openPdfFile(context, outputFile)
        }

        fun openPrinterScreen(context: Context, file: File) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager

            val printAdapter = PdfDocumentAdapter(context, file.path)
            val printJob = printManager.print(
                "My Document",
                printAdapter,
                PrintAttributes.Builder()
                    .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .build()
            )
        }

        private fun createText(text: String, fontSize: Float = DEFAULT_FONT_SIZE): Text {
            return Text(text).setFontSize(fontSize).setFont(getFont())
        }

        private fun createBoldText(text: String, fontSize: Float = DEFAULT_FONT_SIZE): Text {
            return Text(text).setFontSize(fontSize).setBold().setFont(getFont())
        }

        private fun createCenterCell(text: Text, text2: Text? = null, marginTop: Float = 0F, paddingLeft: Float = 0F, paddingRight: Float = 0F, showBottomBorder: Boolean = false): Cell {
            val paragraph = Paragraph(text)
            text2?.let { paragraph.add(text2) }
            paragraph.setMargins(marginTop, 0F, 0F, 0F)
            paragraph.setMultipliedLeading(1.0F)

            return Cell().add(paragraph.setPadding(0F)).setPadding(0F).setPaddingLeft(paddingLeft).setPaddingRight(paddingRight).setBorder(
                Border.NO_BORDER
            ).setTextAlignment(TextAlignment.CENTER)
        }

        private fun createMobileNoCell(): Cell {
            val text1 = createText(FOOTER_MSG_1_BODY_1)
            val text2 = createBoldText(FOOTER_MSG_1_BODY_2)
            val text3 = createText(FOOTER_MSG_1_BODY_3)

            val paragraph = Paragraph(text1)
            paragraph.add(text2)
            paragraph.add(text3)
            paragraph.setMargin(0F)

            return Cell().add(paragraph.setPadding(0F)).setPadding(0F).setBorder(
                Border.NO_BORDER
            ).setTextAlignment(TextAlignment.CENTER)
        }

        private fun createHorizontalDivider(width: Float = DEFAULT_DIVIDER_WIDTH, paddingLeft: Float = 0F, paddingRight: Float = 0F): Cell {
            val line = SolidLine()
            line.lineWidth = width
            val divider = LineSeparator(line)

            return Cell().add(divider).setPadding(0F).setPaddingTop(2F).setPaddingBottom(2F).setPaddingLeft(paddingLeft).setPaddingRight(paddingRight).setBorder(
                Border.NO_BORDER
            ).setTextAlignment(TextAlignment.CENTER)
        }

        private fun createImageCell(image: Image): Cell {
            return Cell().add(image.setHorizontalAlignment(HorizontalAlignment.CENTER)).setPadding(0F).setBorder(
                Border.NO_BORDER
            ).setHorizontalAlignment(HorizontalAlignment.CENTER)
        }

        private fun createPricingCell(total: String, advance: String, due: String): Cell {
            val table1 = Table(3)
            table1.setHorizontalAlignment(HorizontalAlignment.CENTER)

            val padding = 5F

            table1.addCell(createCenterCell(createText("Total"), null, 0F, padding, padding))
            table1.addCell(createCenterCell(createText("Advance"), null, 0F, padding, padding))
            table1.addCell(createCenterCell(createText("Due"), null, 0F, padding, padding))

            table1.addCell(createCenterCell(createText(Constants.CURRENCY_SYMBOL + total), null, 0F, padding, padding))
            table1.addCell(createCenterCell(createText(Constants.CURRENCY_SYMBOL + advance), null, 0F, padding, padding))
            table1.addCell(createCenterCell(createBoldText(Constants.CURRENCY_SYMBOL + due), null, 0F, padding, padding))

            return Cell().add(table1).setBorder(Border.NO_BORDER).setMarginTop(4F)
        }

        private fun openPdfFile(context: Context, pdfFile: File) {
            if (pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(
                    context.applicationContext,
                    BuildConfig.APPLICATION_ID + ".fileprovider",
                    pdfFile
                )
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }

                // Check if there is an application that can handle the PDF intent
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                } else {
                    // Handle the case when no PDF viewer is available
                    // You can show a toast or an alert dialog
                }
            } else {
                // Handle the case when the file does not exist
                // Show an error message or a toast
            }
        }

        private fun getFont(): PdfFont {
            return PdfFontFactory.createFont("assets/fonts/pdf_font_regular.ttf", PdfEncodings.IDENTITY_H)
        }

        class PdfDocumentAdapter(ctxt: Context?, pathName: String) :
            PrintDocumentAdapter() {
            var context: Context? = null
            var pathName: String = ""

            init {
                context = ctxt
                this.pathName = pathName
            }

            override fun onLayout(
                printAttributes: PrintAttributes,
                printAttributes1: PrintAttributes,
                cancellationSignal: CancellationSignal,
                layoutResultCallback: LayoutResultCallback,
                bundle: Bundle?,
            ) {
                if (cancellationSignal.isCanceled()) {
                    layoutResultCallback.onLayoutCancelled()
                } else {
                    val builder =
                        PrintDocumentInfo.Builder(" file name")
                    builder.setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build()
                    layoutResultCallback.onLayoutFinished(
                        builder.build(),
                        printAttributes1 != printAttributes
                    )
                }
            }

            override fun onWrite(
                pageRanges: Array<PageRange?>?,
                parcelFileDescriptor: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal,
                writeResultCallback: WriteResultCallback,
            ) {
                var `in`: InputStream? = null
                var out: OutputStream? = null
                try {
                    val file = File(pathName)
                    `in` = FileInputStream(file)
                    out = FileOutputStream(parcelFileDescriptor.fileDescriptor)

                    val buf = ByteArray(16384)
                    var size: Int

                    while ((`in`.read(buf).also { size = it }) >= 0
                        && !cancellationSignal.isCanceled()
                    ) {
                        out.write(buf, 0, size)
                    }

                    if (cancellationSignal.isCanceled()) {
                        writeResultCallback.onWriteCancelled()
                    } else {
                        writeResultCallback.onWriteFinished(arrayOf<PageRange>(PageRange.ALL_PAGES))
                    }
                } catch (e: Exception) {
                    writeResultCallback.onWriteFailed(e.message)
                } finally {
                    try {
                        `in`!!.close()
                        out?.close()
                    } catch (e: IOException) {
                    }
                }
            }
        }
    }

}
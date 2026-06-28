package in.inspihire.portal.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

@Service
public class OfferLetterService {

    public String generateOfferLetter(String candidateName,
                                      String jobTitle,
                                      String company,
                                      String salary,
                                      String joiningDate) {

        try {

            String folderPath = System.getProperty("user.dir") + File.separator + "offer-letters";

            File folder = new File(folderPath);

            if (!folder.exists()) {
                folder.mkdirs();
            }

            String fileName = System.currentTimeMillis() + "_Offer_Letter.pdf";

            String filePath = folderPath + File.separator + fileName;

            String htmlContent =
                    """
                    <html>
                    <head>
                        <meta charset="UTF-8"/>
                        <style>
                            body {
                                font-family: Arial, sans-serif;
                                padding: 40px;
                                color: #111827;
                            }

                            .box {
                                border: 2px solid #0077ff;
                                padding: 30px;
                                border-radius: 12px;
                            }

                            .header {
                                text-align: center;
                                color: #0077ff;
                                margin-bottom: 30px;
                            }

                            h1 {
                                color: #0077ff;
                                margin-bottom: 5px;
                            }

                            h3 {
                                margin-top: 0;
                            }

                            p {
                                font-size: 16px;
                                line-height: 1.8;
                            }

                            .footer {
                                margin-top: 50px;
                            }
                        </style>
                    </head>

                    <body>

                        <div class="box">

                            <div class="header">
                                <h1>InspiHire</h1>
                                <h3>Official Offer Letter</h3>
                            </div>

                            <p>Dear <b>%s</b>,</p>

                            <p>
                                We are pleased to offer you the position of
                                <b>%s</b> at <b>%s</b>.
                            </p>

                            <p>
                                Your offered annual package will be
                                <b>%s</b>.
                            </p>

                            <p>
                                Your expected joining date is
                                <b>%s</b>.
                            </p>

                            <p>
                                We believe your skills, dedication, and professional attitude
                                will be a valuable addition to our organization.
                            </p>

                            <p>
                                Please accept this offer and report on the joining date mentioned above.
                            </p>

                            <div class="footer">
                                <p>
                                    Regards,<br/>
                                    <b>HR Department</b><br/>
                                    InspiHire Recruitment Team
                                </p>
                            </div>

                        </div>

                    </body>
                    </html>
                    """.formatted(
                            candidateName,
                            jobTitle,
                            company,
                            salary,
                            joiningDate
                    );

            OutputStream outputStream = new FileOutputStream(filePath);

            PdfRendererBuilder builder = new PdfRendererBuilder();

            builder.withHtmlContent(htmlContent, null);

            builder.toStream(outputStream);

            builder.run();

            outputStream.close();

            return fileName;

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}
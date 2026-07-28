package com.mobotechnology.cvmaker.templates.model_utils;

import android.content.Context;
import android.graphics.Bitmap;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.draw.DottedLineSeparator;
import com.mobotechnology.cvmaker.app_utils.AppUtils;
import com.mobotechnology.cvmaker.app_utils.FileUtils;
import com.mobotechnology.cvmaker.app_utils.LanguageUtils;
import com.mobotechnology.cvmaker.app_utils.constants.AppConstants;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class UserSignatureCoverLetter {

    public static void taskForSignatureInLetter(Context context, Font descriptionContentFont, PdfPCell coverLetterCell, Paragraph footer) throws DocumentException {

        if (Boolean.parseBoolean(AppUtils.getDataFromPreferences(context, AppConstants.SIGNATURE_LETTER_ENABLED))) {
            // TODO SIGNATURE_RESUME_ENABLED Works for resume and for coverLetter we need to make another

            PdfPTable coverLetterTable = new PdfPTable(2);
            coverLetterTable.setWidthPercentage(100);
            if (LanguageUtils.isRightToLeft(context))
                coverLetterTable.setRunDirection(PdfWriter.RUN_DIRECTION_RTL);

            PdfPCell signatureCell = new PdfPCell();
            signatureCell.setBorderWidthTop(Rectangle.NO_BORDER);
            signatureCell.setBorderWidthLeft(Rectangle.NO_BORDER);
            signatureCell.setBorderWidthRight(Rectangle.NO_BORDER);
            signatureCell.setBorderWidthBottom(Rectangle.NO_BORDER);
            if (LanguageUtils.isRightToLeft(context)){
                signatureCell.setPaddingLeft(100);
            }else{
                signatureCell.setPaddingRight(100);
            }

            PdfPCell blankCell = new PdfPCell();
            blankCell.setBorderWidthTop(Rectangle.NO_BORDER);
            blankCell.setBorderWidthLeft(Rectangle.NO_BORDER);
            blankCell.setBorderWidthRight(Rectangle.NO_BORDER);
            blankCell.setBorderWidthBottom(Rectangle.NO_BORDER);
            blankCell.setPadding(20);

            /** Reference
             * https://stackoverflow.com/questions/23117200/itext-create-document-with-unequal-page-sizes
             * **/
            signatureCell.setMinimumHeight(120); /** Do not set below 150 */
//            signatureCell.setFixedHeight(120);

            String savedSignatureString = AppUtils.getDataFromPreferences(context, AppConstants.SIGNATURE_BITMAP_STRING);
            if (savedSignatureString.isEmpty()) {
                savedSignatureString = DEFAULT_SIGN_STRING_BITMAP;
                AppUtils.saveDataInPreferences(context, AppConstants.SIGNATURE_BITMAP_STRING, savedSignatureString);
            }

            Bitmap bitmap = FileUtils.stringToBitMap(savedSignatureString);

            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            if (bitmap != null) {
                try {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                    Image image = Image.getInstance(stream.toByteArray());
                    image.setAlignment(Image.ALIGN_BOTTOM);
                    signatureCell.addElement(image);
                    signatureCell.addElement(dottedLineSeparatorBold());
                    signatureCell.addElement(footer);

                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    try {
                        stream.close();
                    } catch (IOException ignored) {}
                    if (!bitmap.isRecycled()) {
                        bitmap.recycle();
                    }
                    coverLetterTable.addCell(signatureCell);
                    coverLetterTable.addCell(blankCell);
                    coverLetterCell.addElement(coverLetterTable);

                }

            }

        } else {

            coverLetterCell.addElement(footer); /** This is added in signature sections */

        }

    }

    /**
     * Dotted line saperator main bold task
     */
    private static DottedLineSeparator dottedLineSeparatorBold() {

        DottedLineSeparator dottedLine = new DottedLineSeparator();
        dottedLine.setOffset(0);
        dottedLine.setLineColor(BaseColor.DARK_GRAY);
        dottedLine.setGap(0);
        dottedLine.setLineWidth(0.5f);
        return dottedLine;

    }


    private static final String DEFAULT_SIGN_STRING_BITMAP = "iVBORw0KGgoAAAANSUhEUgAAA9gAAAHCCAYAAAAU+GGlAAAABHNCSVQICAgIfAhkiAAAIABJREFU\n" +
            "eJzs3X+Qa3V9//H3wrUI15JcbKngYLKtFrwKSWoVhLbJ+hPRMYmt1h+MSaD1d01iO3VQ657lO/6c\n" +
            "du5Z8QdKhz3LDFQYxptbqcjIZc+VUhXFPZfqKKW65w4z1EJlD4IKiOz3j+suez6fk93s7knOjzwf\n" +
            "M4zm7P3xubvZbF7n/f68PxMrKysrAgAAAAAAduSYqBcAAAAAAEAaELABAAAAAAgBARsAAAAAgBAQ\n" +
            "sAEAAAAACAEBGwAAAACAEBCwAQAAAAAIAQEbAAAAAIAQELABAAAAAAgBARsAAAAAgBAQsAEAAAAA\n" +
            "CAEBGwAAAACAEBCwAQAAAAAIAQEbAAAAAIAQELABAAAAAAgBARsAAAAAgBAQsAEAAAAACAEBGwAA\n" +
            "AACAEBCwAQAAAAAIAQEbAAAAAIAQELABAAAAAAgBARsAAAAAgBAQsAEAAAAACAEBGwAAAACAEBCw\n" +
            "AQAAAAAIAQEbAAAAAIAQELABAAAAAAgBARsAAAAAgBAQsAEAAAAACAEBGwAAAACAEBCwAQAAAAAI\n" +
            "AQEbAAAAAIAQELABAAAAAAgBARsAAAAAgBAQsAEAAAAACAEBGwAAAACAEBCwAQAAAAAIAQEbAAAA\n" +
            "AIAQELABAAAAAAgBARsAAAAAgBAQsAEAAAAACAEBGwAAAACAEBCwAQAAAAAIAQEbAAAAAIAQELAB\n" +
            "AAAAAAgBARsAAAAAgBAQsAEAAAAACAEBGwAAAACAEBCwAQAAAAAIAQEbAAAAAIAQELABAAAAAAgB\n" +
            "ARsAAAAAgBAQsAEAAAAACAEBGwAAAACAEBCwAQAAAAAIAQEbAAAAAIAQELABAAAAAAgBARsAAAAA\n" +
            "gBAQsAEAAAAACAEBGwAAAACAEBCwAQAAAAAIAQEbAAAAAIAQELABAAAAAAgBARsAAAAAgBAQsAEA\n" +
            "AAAACAEBGwAAAACAEBCwAQAAAAAIAQEbAAAAAIAQELABAAAAAAgBARsAAAAAgBAQsAEAAAAACAEB\n" +
            "GwAAAACAEBCwAQAYMs/z5NChQ+J5XtRLAQAAQ0TABgBgiDzPk1KpJJVKRUqlEiEbAIAUI2ADADBE\n" +
            "9XpdXNcVERHXdcU0zWgXBAAAhoaADQDAkJimKbZt+64Vi8VoFgMAAIZuYmVlZSXqRQAAkDau62ot\n" +
            "4eVyWQvcAAAgPahgAwAwBK1WyxeuM5mMWJYV3YIAAMDQEbABAAiZYRhapdo0Tcnn85GsBwAAjAYt\n" +
            "4gAAhMhxHCmVSr5r1WpVer1eRCsCAACjQsAGACBEpVJJHMdZe5zJZMR1XclmsxGuCgAAjAIt4gAA\n" +
            "hMQwDF+4FhGxLItwDQDAmKCCDQBACGgNBwAAVLABAAhBq9XyPc7lcqFPDfc8T6ampmTPnj1MJAcA\n" +
            "IIYI2AAA7NCoWsObzabYti2e50m32xXXdUP98wEAwM4QsAEA2AHHcWRmZsZ3rdFoSKVSCf3vWn+u\n" +
            "tud5VLEBAIgZ9mADALADo5wablmWrxU9m83K0tISQ9QAAIgJKtgAAGyTaZojnRpeq9Ukk8msPfY8\n" +
            "jyFqAADECAEbAIBtcF1Xaw2vVqtSq9WG9ndms1npdDq+a7Ozs0P7+wAAwNbQIg4AwDZMTU2Jbdtr\n" +
            "j4fZGr6e67oyOTnpu7a0tCT5fH6ofy8AANgcFWwAALbIsixfuBY52i4+ir3Q+XxeqtWq7xpt4gAA\n" +
            "xAMBGwCALfA8T2sNL5fL0mw2R7YGtQ19fn5+ZH83AADoj4ANAMAWmKapnT896uOy1IDtOA5nYgMA\n" +
            "EAMEbAAABuS6rjZUbHp6euT7n7PZrNYmrrasAwCA0SNgAwAwIMMwxPO8tceZTEab6j0qxWLR95gK\n" +
            "NgAA0SNgAwAwAMdxtL3OoxpsFkStmqvncQMAgNEjYAMAMIBut+t7nMvlRjrYTKUG7PWVdQAAEA0C\n" +
            "NgAAm7BtW9vjPOrBZiq1Rfzw4cMRrQQAAKyaWFlZWYl6EQAAxNnU1JQvYJfL5VgMFZuYmPA95kc6\n" +
            "AADRImADALAB27ZlamrKd21paWnkk8ODELABAIgXWsQBANiAaZq+x9VqNRbhGgAAxA8VbAAA+nBd\n" +
            "VyYnJ33XFhYWpFKpRLMgBRVsAADihQo2AAB99Ho93+NCoRCbcA0AAOKHgA0AQB/qILMoj+VSqede\n" +
            "l8vliFYCAABW7Yp6AQCAo2cYHzhwQGzbFtd1JZ/Py/T0NHt9I7T6NVmvVqtFtBqd67pRLwEAACgI\n" +
            "2AAQofn5ebEsK/DIp16vJ/v376clOSJqhbhQKMTqhoe6Pp4nAABEj4ANACPmeZ7Mzs6KaZried6G\n" +
            "v86yLIJTRNQAWywWI1pJMPWmTNzWBwDAOCJgA8CIuK4r8/PzmwZr9fcgGurnPm4B9vDhw77HcVsf\n" +
            "AADjiIANAEPmeZ50u12xLGvDX1coFKRYLMr8/PxoFoYNxbmC7bqu7yZNJpOJVfs6AADjiiniADAk\n" +
            "nufJzMyMTE5O9g3XmUxG2u22LC0tieM4sZpSjfiiPRwAgHiigg0AQzA/Py+GYfRt8c7lcmIYhhao\n" +
            "1aopVUkEmZ2d9T2O03RzAADGGRVsAAiRbdsyNTUlzWYzMFzncjmZm5sT13UDq9Xq3mwCdnTU4XJB\n" +
            "k96j4LqudiOGgA0AQDxQwQaAEGy2zzqTyYhhGNLpdDb8c9RQns1mQ1ohtkq9uaGG2qj0ej3f43K5\n" +
            "zI0YAABigoANADs0OzsrhmH0nQw+PT0tnU5noLAc98nV40T93B85ciSilfip7eHs2wcAID4I2ACw\n" +
            "TY7jSKvV6lvZbDQaYhjGlqqLaoijgh0dNWDHoYLd6/W0mzC0hwMAEB/swQaALVptBy+VSoGhq1Ao\n" +
            "yMLCgliWteXWXSrY8VIul32PNztqbdi63a7vcaPR4CYMAAAxQsAGgC3o9XpSKpXENE3tY5lMRvbt\n" +
            "2yeO42gDsgahhvVcLrfdZSIk6tdxZmYmmoWIBE6lNwwjkrUAAIBgBGwAGIDneVKv16VerwdOB69W\n" +
            "q+I4zqZDzDb7O9ZjcFX01K+n67rakLFRcF1X23vdbrd5jgAAEDMEbADYxOzsrExOTgYGq1wuJwsL\n" +
            "C9Lr9XYcdtRjoGgPj142m5VGo+G7NjMz03eg3TCs3txZ/3euTqUHAADxQsAGgD5c15WpqSnpdDqB\n" +
            "gWp6elpc191WO3i/v289qpPxoAZZx3FkampqJCHb8zyZmprStg+YpsneawAAYoiADQABLMuSUqmk\n" +
            "VZVFjg4xW1xcDL2CyICzeMrn89Jut33XVkN20PMjLKs3eNRw3Wg0OJoLAICYmlhZWVmJehEAEBee\n" +
            "50mr1QpsB19ty93JPuuNTExM+B4vLy9TpYyRZrMp8/Pz2vVarSb79u0LrePA8zyZnZ0V0zS1Knmj\n" +
            "0Yh8kjkAAOiPgA0Av2HbtrbXdVW5XN7WsVuDchxHSqXS2uNMJjPSfb4YTL+QLXI0aNdqNalWq9u+\n" +
            "MTI/Px84LVyEcA0AQBLsinoBABAH3W6379FbpmkOvSVXbQMOa183wmVZlmSzWW2it8jRI9xWOx9q\n" +
            "tZpUKhUpFotSKBQ2DNwHDhxY+739bqoQrgEASAYCNoCx5jiOtFotLeCKHN1rHcZ08EHXsR77r+Nr\n" +
            "9YZLp9ORQ4cOBf6a9WFb5Og0cvVr6jjOpl0KuVxODMNgzzUAAAlBiziAsTU7OyuGYfSdED7KY5BK\n" +
            "pZIvZC8sLFDFTgDbtqXZbMqRI0dC/XMzmYx0Oh3pdDrswwcAIEEI2ADGzuq5wkEToHO5nFiWNfJw\n" +
            "y4CzZHMcRyzLkl6vt6OwnclkpFariWEYHNMGAEACEbABjJVeryetViuwat1oNCI5X9i2bZmamlp7\n" +
            "nMvlAodcIRlc15VeryeO44jrun3byFflcrm1AWl0LQAAkGzswQYwFjzPk5mZmb6DzCzLklqtFsHK\n" +
            "2H+dNvl8XjvKzXVd7aZJPp+nSg0AQMoQsAGk3kaDzIZ9/NYg1FZ1qpjpQ5gGAGA8HBP1AgBgmHq9\n" +
            "nkxNTQWG6+npabFtO/Lgo7YQE7ABAACSiT3YAFJrdnZWa9UVOXr8lmVZsWjFdl1XJicn1x5nMplN\n" +
            "j24CAABAPFHBBpBKrVYrMFy3222xbTsW4VpEbw+Py7oAAACwdezBBpAqGx3BNTc3J81mc+Rr2gj7\n" +
            "rwEAANKDgA0gNfoNM8tkMtLr9WIZXtl/DQAAkB7swQaQCrZtS71e1/Yvx2m/tUrdfy0iwksyAABA\n" +
            "clHBBpB4lmVJq9XSrhcKBbFtW7LZbASr2pzaHl4ul6NZCAAAAELBkDMAidbtdgPDdaPREMdxYhuu\n" +
            "Rdh/DQAAkDYEbACJtDrMzDRN7WP79u0Ty7JGv6gtYv81AABAurAHG0DieJ4nU1NTgcPMTNOM3aTw\n" +
            "IOy/BgAASB/2YANIFMdxZGpqShtmlslkYnW+9WbYfw0AAJA+tIgDSIx+4bpQKIjruokJ1yLsvwYA\n" +
            "AEgjAjaAROgXrhuNRqwnhffD/msAAID0YQ82gNjbKFwnYZiZynEcKZVKa48zmYz2bwMAAEDyUMEG\n" +
            "EGuWZaUqXIvQHg4AAJBWBGwAsWVZlrRaLS1cJ+UYrn4I2AAAAOlEiziAWFoN16q5ublEHMO1kYmJ\n" +
            "Cd/jpaUlyefz0SwGAAAAoaGCDSB20hyu1ep1LpcjXAMAAKQEARtArKQ5XIuI9Ho932PawwEAANKD\n" +
            "gA0gNnq9XqrDtQjHcwEAAKQZe7ABxEK/o7jSFK49z5M9e/b4ri0vLyfuDG8AAAAEo4INIHLjEK5F\n" +
            "9PbwQqFAuAYAAEgRAjaASI1LuBbRB5zVarVoFgIAAIChoEUcQGRc15VSqTQW4VpEZM+ePb5/6+Li\n" +
            "ohSLxQhXBAAAgDBRwQYQCc/zpF6va+F6eno6leHacRzfvzWTyRCuAQAAUoaADWDkPM+TqakpcRzH\n" +
            "d73RaIhhGNEsasg4ngsAACD9CNgARq5erweGa8uyolnQCBw4cMD3mP3XAAAA6cMebAAj1Wq1tCBd\n" +
            "Lpe1AWBpEnQ819LSkuTz+WgWBAAAgKGggg1gZCzL0sJ1oVDQ2qfTJuh4LsI1AABA+hCwAYxEr9eT\n" +
            "Vqvlu5bL5cS27dSfBa1W59l/DQAAkE67ol4AgPRzHEcL15lMRnq9XurDtQj7rwEgSebn58V1Xcnn\n" +
            "89JoNKJeDoCEYQ82gKHyPE9KpZK4ruu7vrCwMBaVXMdxpFQqrT3OZDLa0WQAgHhQ54Tk83nZv38/\n" +
            "xyoCGBgt4gCGqtVqaeF6bm5uLMK1iL7/muo1AMST67ranBDXdaVUKqX6lAsA4SJgAxga0zS1gNlo\n" +
            "NKTZbEazoAio7eHjcmMBAJJmoxDdarVkZmZmdIsBkFi0iAMYCsdxZGpqytcOXSgUtPOv08x1XZmc\n" +
            "nPRdW15eHot95wCQNLVaTbspqmo2mzI3NzeiFQFIIirYAELneZ60Wi1fuF4dajZO1OnhhUKBcA0A\n" +
            "MXX48GHf4+npaclkMr5rlmWJYRgjXBWApCFgAwhdt9vVKtWWZY3d2c/qDYVxao0HgKRR54UYhiG2\n" +
            "bWshe2Zmhj3ZAPoiYAMIlWVZ2huPRqMxlsO92H8NAMkQ1HEkIlIsFgNDdqvV0n4PAIgQsAGEyHEc\n" +
            "6Xa7vmuFQkFM04xoRdFRq9e5XI5jXgAgptSwvP71ul/IrtfrYzVXBMBgCNgAQtFv37VlWWO571h9\n" +
            "s0b1GgDia7PX7GKxqN0s9jxP6vW67+ceABCwAYQiaN+1aZpjW7VV28PHsUUeAJLi0KFDvsdBN0WD\n" +
            "Joi7riv1en2YSwOQMARsADtm23bgvutxHerlOI42LIeADQDxpN4czuVyfYdyNptNaTQavmu2bUun\n" +
            "0xnW8gAkDAEbwI61Wi3f43Hdd71KbTWsVqvRLAQAsKmN9l8HsSxLyuWy79rs7CyTxQGICAEbwA4Z\n" +
            "hqFVa8d13/Wq+fl532Oq1wAQX9uZmdHr9SSXy/muBW2VAjB+JlZWVlaiXgSAZHJdV0qlkm/AS7vd\n" +
            "Huvqted5smfPHt+1paWlsTsDHACSYs+ePb6fY4uLiwPND3EcR0qlku9asViUhYWFsb7JDIw7KtgA\n" +
            "tq3b7WpTww3DiG5BMaAez1UoFAjXABBTjuNoP8cGHc5ZLBa1oWdBx1UCGC8EbADbYtu2FiZN0xz7\n" +
            "u/bq54T2cACIr50eqRg09MyyLPZjA2OMgA1gW9TBZuVyeWynhq/H8VwAkBw7DdgiR28uFwoF37Vu\n" +
            "t6vNJwEwHgjYALbMNE3tjcO4t4aL6NXrXC43tueAA0ASqOdfb+emaDabFcuyJJPJrF3zPI/zsYEx\n" +
            "RcAGsCWe58nMzIzvWqPR2NZd/7ShPRwAkiNo//V2Z2YUi0VtwKfjONx8BsYQARvAlnQ6He0NyThP\n" +
            "DV9PrYRw0wEA4iuM9vD1ms2mVKtV37WZmRnt7wGQbgRsAANzHEc749kwjLEfbCZy9HOzvm0+k8lQ\n" +
            "wQaAGAs7YIuI1ioucnRmyfob0wDSjYANYGBqpbpQKEin04loNfGitodTvQaAeBtG11E2m9V+Hriu\n" +
            "y9FdwBghYAMYiOu6WvWa1vAnMT0cYWm1WjIxMSGTk5PiOE7UywFSyXVdraoc1lDKSqUi7Xbbd82y\n" +
            "LC14A0gnAjaAgaiDWsrlMlXa33BdVwtCBGxsh23ba+fnUvUChkdtDy+Xy6H++YZhaEd30SoOjAcC\n" +
            "NoBNBVWvOfP6SWpVolwusy8d26K+6bdtm7N0x4jrutJqtWTPnj0yOTkprVaLr/+QDGP/9XqrR3et\n" +
            "53metFqtUP8eAPFDwAawKbV6ncvlCNjrqDcfqF4jTLSVjo9utyuWZYnneeK6rliWJaVSiefAEIzi\n" +
            "1IdisSjT09O+a71ej68nkHIEbAAb8jxP21/MuZ5P8jyP9nAMFUf8jAfbtgODl+d5Uq/XtWoots91\n" +
            "Xa0zYFhbnmgVB8YPARvAhnq9nnbuNdXrJ6lviAuFguTz+WgWg1RSK21Ip80CdKvVImSHZNj7r1W0\n" +
            "igPjhYANYEOzs7O+xxzL5acGbG4+IGye51HFHgNqp1C73Q48T5mQvXPq6/awu45oFQfGCwEbQF+O\n" +
            "42jtzwTIJwW1z9MejmEgYKeb2imUy+XENE2xbTswZPN82JlR7L9W0SoOjA8CNoC+1EpJtVql/Xkd\n" +
            "2sMxKgSqdFNfS1YDX7FYDKxYE8y2z3EcbdtTWOdfb4ZWcWA8ELAB9KVWZ6le+426zRDji33Y6bZR\n" +
            "J0ytVpO5uTnfxzkjffuGfTzXRmgVB8YDARtAIMdxRjZlNYloD8cwbFSppoqdTrZtaxVV9bWk2Wxq\n" +
            "wcyyLILZNvTrFhiVoFbxbrdLRwKQIgRsAIHUNyHValWy2WxEq4kf9fOTy+VG1maI8UTATqdBO2HY\n" +
            "wxsOtRskihujaqu467ocfwmkCAEbQCCqsxujPRyjRsBOp6281rKHd2eCboxGMTcjqFV8dnaW73Eg\n" +
            "JSZWVlZWol4EgHjxPE/27Nnju7a8vEwFe52JiQnf48XFRSrY2LHJyUlta8Z6/MhOF8dxpFQq+a5t\n" +
            "9jU2DENmZmZ81xYWFtjCM4Bmsynz8/Nrj9vttpimGdl68vm8HDlyxPd4cXGRn7VAwlHBBqBRj+Yq\n" +
            "FAr8wF+H9nAMixquc7mc7zEVrnRRv57VanXT39OvVRybi9vgTlrFgXQiYAPQRDllNQloD8eoqN97\n" +
            "BOx0WV9NFRn8tYRgtnVBZ41HfWO0UqlIu932XZudndVucgNIFgI2AI36Jj7qNyFxE7cqCNJBfVOd\n" +
            "y+W0gK0+95BcnudpX/NBb2YWi8XAYLbR9oJxF/X08H4Mw9A6VehIAJKNgA1Ao05ZjcsbkTiwLCt2\n" +
            "VRCkgzoNOp/PaxVNx3GYGp0S6o3MQqGwpYFbhmFIJpNZe+x5HmdjbyCugzuz2azWkeA4Dh0JQIIR\n" +
            "sAFsKoopq3FFezhGKZvNavttaRNPh51uxclms9qArl6vx/MjgNoeHnTWeJQqlYo0Gg3ftZmZGVrF\n" +
            "gYQiYAPw2WzI0jjzPI/2cAxNv60Z7MNOpzA6hZrNppTLZd812ot1SbgxapqmryNBROhIABKKgA3A\n" +
            "Rw3YVK+fxPRwDJPa+r06uZ992OkTtP96u6FPrWIz8Eyn3syIY8AOahW3bTvSY8QAbA8BGwAGNDs7\n" +
            "63vc6XQiWgnSqN/AKzUMuK7LMKuEU7sQ1Cr0VjDwbGO2bfs+F3FrD1+vVqtpR7XNzMzwtQQShoAN\n" +
            "wIcjuoK5rhtaxQkI8uCDD/b9mBrAaBNPtrBfZxl41t/MzIzvcdxft9VWcb6WQPIQsAFgAGp7+FYn\n" +
            "/gKb2ejIJvZhp4vasrzTrSYMPAvmuq72OYh751E+n9da/Hu9nvYzCEB8EbAB+LAHO9j8/Lzvcdzf\n" +
            "pCFZNjt6S626sQ97c/V6XSYmJqTVasXqaLOdnH+9EQae6dSgWi6XEzE3o9PpBH4t4/Q8BtAfARuA\n" +
            "DwFb5zgO7eEYKvX5pb65LhaLWtsoR/j0Z5rmWsXPsixteFSU1K9boVBYG2i3Uww8e1LST31Qn7Oe\n" +
            "53FjF0gIAjYAbEJ9o1OtVkN7QwyIbF7BFtFv6sQpNMaN+vmMU3vtMOdcBA08G9chWaZp+p4HuVwu\n" +
            "UQE7n8/L9PS079r8/PzYt/0DSUDABoBNqFUQqtcI2yAtw+o1dR8v+ovT56rfeedhUQeeiYxnq3ga\n" +
            "tvUYhiGFQsF3jVZxIP4I2ACwAcdxEnPEC5JLrTAGdUiozzv1uYmNxaWlXg37YZ/UEDTwzLbtWFXx\n" +
            "h82yLO11O0nV6/XUThXXdTkbG4g5AjYAbEB9I1Or1WgPR+jUoBxU1cxms1o1i3bRYEHfo3H4XKkh\n" +
            "P5PJDGXORdDAs263OzaVT7V6neTX7X5t/3G5YQRAR8AG4MNxQH60h2MUBj22SX3+jVNVciuCPn9x\n" +
            "CCTDmB7ez7hWPm3b1n5uJX3Qm2EYksvlfNfGse0fSAoCNgD0YVmWr+JDeziGQa1eZzKZvtU29fkX\n" +
            "p73FcXf48OGolzD0/dfrBQ3JSnvl0/M8LXhWq9XEn4aRzWa1GyaO4yT+xgGQVgRsAOhDrQ4mdQ8f\n" +
            "4m2Q9vD1H1tfyfI8b+y7TIIEVYYdx4m8RVoN+cOsYIscHeylVj673e5Q/84omaapfT8lcbhZkEql\n" +
            "ItVq1XdtdnaWOQxADBGwASCA67pae3ha3qghXrZa1VRDGW3ig4vyZkTQ2eXDDtj9Bp6lsVXccRyZ\n" +
            "mZnxXWu320P/HI+SZVm+CfFBFXsA0SNgA/BRW+nG9e642o5XKBQS32aIeFK/xzZ7nqlt4uqNIByl\n" +
            "DoQTifZmhBqug9Y3DLVaTat8zszMRF7ND5saNHO5XOpaqPvdMFF/XgGIFgEbgA8B+6g0nKGKZFDb\n" +
            "hjerYNdqNV8Vy3XdVO+r3a6gfexR7lkf5f5rlWmaqa58mqapfQ9YlpXYyeEbGfcJ8UASELAB+Khv\n" +
            "+sZxiJJt29qNBYabYVjUYDBI8FKfj1SwBhPlzYhRt4evl8/ntWpur9dLxf5913W11vBqtZqq1nAV\n" +
            "reJAvBGwAfhks1ltKE4a3oRthRpWGo1GKishiJ4aunK53EDPNdrEty+qmxGDHsU2LJ1OR2tLb7Va\n" +
            "ia98qv+GTCaT+htO+Xxe66pKyw0TIA0I2AA043wWtud5Wns408MxLNupXovQJr4TUdyMcF1XC7Kj\n" +
            "Dtgi6Tsb27Is7eeTaZpjcUPUMIxU3jAB0oCADUCjBmw1cKaZOgQpl8ulutUQ0dpuwBahTXwz/b5v\n" +
            "Xdcd+U1D9eus7qEdlWKxKO1223ctqWdjO46jHTlWLpfH6oZo0A2TtA12A5KIgA1Ao74xdV13bN68\n" +
            "z87O+h6P05s1jF6YAZs28cGNumob5f5rlWEY2jagpO3f9TxP6vX62LWGq4JumMzOzibyhgmQJgRs\n" +
            "AJp8Pi+NRsN3bRyq2I7jaG9MCNgYpp3sy6VNfPsOHDgw0ip2lBPEVUFHPTmOk6hW8ampKW0QpWma\n" +
            "Y3mUYhpumABpQ8AGEEhtM7NtO/V7sdXqR7VaHcs3bBgNNQxnMpktP99oE9++Vqu17RsSruvK/Py8\n" +
            "dLtdmZ2d3fQ4w6gHnKn6nY2dhGMZg75u7XZ7bG+GZrNZ7fs+aTdMgLQhYAMIFFTFTvtZm2qVnqO5\n" +
            "MEw7aQ9fRZt4f+prlfp65rquTE1Nyezs7ECva4cOHZKZmRkplUoyOTkpzWZTTNOUTqcjk5OTfW9u\n" +
            "hHEjZRiSeNRTq9XSPs/lcnnsw2SlUknsDRMgjSZWVlZWol4EgHiybVumpqZ819rtdirfzFiW5Xtz\n" +
            "mclkUn0zAdHrdDq+Pf/T09PbGlCUzWblwQcfXHu8sLDAYD45GjrWV44XFhbEtm3tzOT1vz6fz/vC\n" +
            "r+d54jjOwN07QZ979bWlXC7HphtIXZuIyL59+7QjoOIgKFwXCgWxbXsspoZvxvM8yefzvteCSqUi\n" +
            "CwsLEa4KGFMrALCBdru9IiK+//bv3x/1skJXqVR8/8Z2ux31kpByxWLR95xbWFjY1p/TaDR8f06j\n" +
            "0Qh1nUlVLpcDP7/q5yvM//L5vLYO9TV0enp6tJ+ITaifp2w2u7K0tBT1snyazab2uc5kMiuLi4tR\n" +
            "Ly1W5ubmxuLnNRB3tIgD2NA4nLUZdGzPuO7nw+iE0SIuoj9X5+fnU/X9GTbLsmRubs7XHr0dhUJB\n" +
            "pqenfdeCTlwI6+s8LHFvFQ+qXGcyGbFtO3afy6g1m03tCLi0/bwGkoCADWBDQQNUPM+Tqamp1PzQ\n" +
            "VlveC4UCb9wwVOoNnVwut+0210qlok0RZtjZxprNpriuK3Nzc9rnrp9cLieNRkPm5uZkeXlZHMcR\n" +
            "wzC0vd3qUX/qgLO4te/n83ntNdC27cjPU/Y8T0qlEuF6i4J+Xsex5R9IM/ZgAxiIYRja3sVisSgL\n" +
            "CwuJ3/+2Z88e382Cubk5KtgYKtM0pdvtrj2uVqvS6/VC+/Py+bwsLS3taI1JF7QHu1+4Xd1r7TiO\n" +
            "duOwUqlIsVjs+zrneZ7s2bPHd21xcVGKxaI4jiOlUmntei6Xi+3gqVrmW4j5AAAgAElEQVStpg3J\n" +
            "W/13jJrjOFKv17XPFeF6MEE/r5nNAIxQ1D3qAJIjaO9isVhcWV5ejnpp26buWctkMlEvCWOgWq36\n" +
            "nnf79u3b0Z+3vLysfW9ud093WvTbgz0M6tdzdYaD+vpSrVaHtoadWl5eXslkMtqe8lG/vhuGEbi/\n" +
            "vVAoxG5veJwVCoVN5wMAGA5axAEMzDRNbT+24ziJbhdXj+aico1RCLttOJvNaq3KtImPjvq6sVoJ\n" +
            "Viuwca68Bm0HWj3KbBRWT60Iak1fnRYeh+PNkkJt+3ddN/K2f2BcELABDCybzYpt231DtjrMJ+6C\n" +
            "jt9hrxqGzXVd3w2pTCYTSvBi2Jnf+uOKRGSoW1nU88hd1w0cnhjngC1y9N/Rbrd91xzHGerQM9d1\n" +
            "pV6vy9TUVODxZe12WxzHSfxWpFGrVCra13JmZiZxP6eBJCJgA9iSzUJ2kqpm6h3+crlMhQRDp4aI\n" +
            "sPZFMuzMb9TTu6vVqu9xr9eTw4cP+64l4fXFNE3t3xJ0XvZOua4rrVZLJicnA+cPZDIZ2b9/v/Y6\n" +
            "jcEZhqG9Jqyf1QBgOAjYALasX8hePd4lCceCeJ6nDfSheo1RGGZVU30OqxOtMTzqjRLLsrTXwbhX\n" +
            "sFdZlqW9vluWJfV6fcev7euDdb8bQNVqVVzX1ToDsDXZbDZwQjw3LYDhYoo4gG3zPE8Mwwh8E5/P\n" +
            "52Vubi62U0vVikycp/siXSYnJ33PtTCn+wZNtB7X6cETExO+x8N+u+O6rkxOTvb9eLlcDmyBjivX\n" +
            "daVYLGqt9ts5PeLQoUPS6/Wk1+tt+DpbLpfFMIyxfL4OkzohPpvNyuLiYiI6KoAkooINYNtW747v\n" +
            "379fMpmM72Orw3H67auLmnqECcPNMAqre3PXCzNMMOzsqKDjnYYtn89veKZ20sJMPp8X27a1z53j\n" +
            "ODI5OSmtVqvvfl7HceTAgQPSarVkz549UqlUxDTNvuG6XC7LwsKC2LZNuB4C0zR9X0fP82gVB4aI\n" +
            "gA1gx2q1mjiOo7UUijw5GTZOQdu2be2NHgEbo6B+D5TL5dD/DoadRTe9e6OW5qQFbJGjnzfXdQO3\n" +
            "A1mWJaVSSSYmJmRiYkImJyfX/n+pVJJarRbYJr9eLpeTubk5gvWQ5fN5bYL4akcBgPARsAGEIp/P\n" +
            "i+M42tTSVatBe6Oqx6ioFb1qtZrIN79InmENOFP/TLWSyp7L0djo65nUALk6c0PtjFBtZYtNtVqV\n" +
            "ubk5cV2Xm5sj0ul0tBt63W537G6+AaNAwAYQKtM0ZWlpSZtCu2q16jE5OSmzs7Mj3/fseZ529jXD\n" +
            "zTAqYZ9/3c+4Dzsb9QTxVRtVsJMy4CzI6hnZc3NzG7bB95PJZKTRaMj+/ftleXlZer0ewToCnI0N\n" +
            "jAYBG0Do8vm89Ho9WVhY6NsC67qudDodmZyclHq9roXeYVGr17lcLrGVJSSL53lD3X+9XrPZ1PZc\n" +
            "jtNebLUqN8ozlINe8zKZTCrOcW42m+K6riwsLEi1Wu37+p7L5aRcLku73ZbFxcW151+tVkvF5yGp\n" +
            "isWiTE9P+67Nzs7GZvsWkBYEbABDU6lUxLbtDYO2iKxVM/bs2SOtVksOHDgwtLY1tZJH9RqjMor9\n" +
            "16uy2az23FYH+6VZlG2vQVXsJFevg1QqFen1emLbtqysrMjKyoosLy+v/X/XddeOg0rbvz3pOp0O\n" +
            "Z2MDQ0bABjB064P2Rvv41lc59uzZI6VSSWZmZrS22u2yLIvhZojMMM+/DqI+t13XHZuhRmqL+Ci7\n" +
            "VIL+rnGY8UBlOhlW2/3XcxyHVnEgRARsACNTqVTEsixZXl6Wubm5wKnj663+0K9UKjIxMSH1el1m\n" +
            "Z2e3PSRNbUNvNBq8KcTIrD+HVmT4oS+fz2s3tMZlL/aRI0ci+7uLxaJ2tNU4BGwkR6VSCXxtGPVM\n" +
            "FCCtJlZWVlaiXgSA8eU4jliWJZZlyYMPPril31ssFn3/bdRyuzrFfL2lpSXe+GIkXNeVyclJ37VR\n" +
            "/PgN+nsXFhZSP3dgYmLC93jUb3UqlYqv82Z6epoKIWLF8zzJ5/O+n7uVSkUWFhYiXBWQDlSwAUSq\n" +
            "WCyKaZrieZ4sLCxIu93etLK9ajWcdzqdtSp3qVSSVqsls7OzcujQobU78ur0VI7mwiiprdn9puyH\n" +
            "LZ/Pazee0n5kl9qKv52p12GL+mhCQJXNZrXXAtu2x2oYIjAsVLABxJLneWtDdGzbDr3l0zAMaTQa\n" +
            "hGyMRK1W87WI79u3b2QD9sate8OyLGm1WmuPq9XqyPeeqxX0bDYry8vLI10Dxs+tt94qP/7xj+UN\n" +
            "b3iDHH/88QP9HrXbIpvNytLSEtungB0gYANIhNUBTbZti+M4oQbuYrEo2WxWstns2uCp1Wsiw532\n" +
            "jPGgBq5RB1z1TXSj0UhtparT6fj2mkfRnq1+vUVEFhcXmaiNofnyl78sr33ta0Xk6M+vxcXFgX6f\n" +
            "67pSLBZ9reJpfn0ARoGADSCRPM8Tx3HWAnfYoTtIPp/3haL1IXxV0N5WAvp46/V6Uq/X1x7ncrmR\n" +
            "DxNSq7oiIsvLy6msUqk3E/bv3x94dNawBHUMiIy2awHj5cc//rEUi0V56KGH1q4dPHhQXvKSlwz0\n" +
            "+w3D0I7xG4dZDcCwELABpMZq6F79z3VdcRxny8PTojLom5lhvOlZX70fhUwmMzbVPLWi2m63I9kH\n" +
            "nc/nfTeh0jp4a8+ePb5zsEddOe4XsKkKYhh+/vOfy3nnnSeHDx/Wrp9wwgkD/znFYtH3Z+TzeVlc\n" +
            "XEzlTThg2AjYAFLL8zyZnJz0vdlePZokaeF7XKldA6uCbgiov7ZQKMTizeHk5KSvYj3qiuoqtYqd\n" +
            "zWZlcXExVXuxPc+TPXv2+K6N+m1OUDVQ5Ojzc2lpaaRrQfqdf/75ctNNN/muzczMyIc//OEt/TlB\n" +
            "N4bSehMOGDYCNoDUMk1Tut3u2uNMJiOu62qha3XqsOu6a0HIcRzxPE88z9MqA0ie9e38qx0Aq/87\n" +
            "zBb+qI7nCuJ5nhSLRV8VO21VVTUklMtlbar4sPUL2CLpbctHNN7znvfIZz7zGd+1qakpOXjwYOAc\n" +
            "gM2o3TYizA4AtmNX1AsAgGFR3yh0Op3AN7eDtlyvD+AiT4bw9YLezK/fD4porD8mqV/gqlQqUiwW\n" +
            "JZ/Pb3qu+qCiOp4rSDabFcMwfFXs+fl5MQwjNVVs9Wsbxb9ro0DvOA77WhGKT37yk1q4PvXUU+X6\n" +
            "66/fVrgWOXpzqNfr+W7CdbtdzsYGtoiADSCVLMvyheFMJrPjAUNqC3LYb5QHrbQNoyK3un99VOLY\n" +
            "GbB6JNx6xWJRKpWKNBqNbVVx1D8v6nDVbDbFMAzfG2jDMFJTxY7b51tl23bs1oTkueKKK+T973+/\n" +
            "79ru3bvly1/+spx00knb/nNXz8ZeP5TRtm0xTZMBfcAW0CIOIJVKpZIvMKatFXZcqF0Dq4JuCKi/\n" +
            "NuzOgWw2K7VaTdrt9sBhO+rjuYIETRSPw7rCEPWAs6A1rMfrEHZqbm5OLrroIu36TTfdJK94xStC\n" +
            "+TtqtZocOHBg7XEa5zUAw0TABpA6QcNa0hIgsD2rlc3VYL7+f7dTSa9UKtJsNteG5gWJw/Fc/agT\n" +
            "gyuVSuLbQB3HkVKptPY4k8n0DbrDtFF7bhR7wpEeV155pVx88cXa9V6vF+r2E8/zJJ/P+4aA1mo1\n" +
            "2b9/f2h/B5BmBGwAqTM1NeV7E0vVCJtRz1V3XXeg4F2pVGTfvn2BVdJmsynz8/Nrj6M6nitI0E2o\n" +
            "pJ97q1bmq9Wqtgd+FDbb/8rbLmzHqML1KnVIqEh0JyAASXNM1AsAgDAF7aNtNpuRrAXJkc1mpVKp\n" +
            "rA35cRxHlpeXZW5uThqNhmQymcDfZ9u2lEol7Y2oiPhaLEXitR+4UqloQ9z6Tb5OiqD981GvoVAo\n" +
            "aL8mLl0MSI6rrrpK/uqv/sp37bjjjpOvfOUrQxuc2Ol0tNeIVqsVSVcIkDQEbACpooaEcrkcq2CD\n" +
            "5Mhms9JsNsWyLPE8T/bv39/3zaxpmjI1NbX25lOdMJ/JZGJX+VHPtw26OZUkasdBHL7vs9msFlII\n" +
            "2NiKK664QhqNhq/z4alPfarceOON8qpXvWqof7faceN5HudiAwMgYANIjaCAwJsBhKVWq0mv15Ol\n" +
            "paXAoL3adu15nrYlIW7hWiS4ih1UiU+CoKF3UQTsoOqeOvshyTcxMFpXXHGFvO1tb/NdO/744+Xg\n" +
            "wYPaFo9hKBaLMj097bs2OzvLcxjYBAEbQGpQvcYo5PN56fV6srCwILlczvcxx3Fkamoq1u3h66k3\n" +
            "AhzHSeS8gkFas0chKOQzXBHb8elPfzowXN98881y7rnnjmwdhmFor3NJvREHjAoBG0AqWJalvcmO\n" +
            "y0AppFOlUhHHcbQq8OqQtPXiWMEWOXqzQJ2E3u12E7fPMs7nX6t7wan+YTOmacrf/M3f+K497WlP\n" +
            "G3m4XhV0I47uMKA/AjaAVFCr141GI5IhRxgv2WxWbNvecNBQtVqVbDY7wlVtjWEYviFuSdxnqZ55\n" +
            "HlXAVm+s5PP5WH/tET/T09NahfhpT3ua3HLLLZGEa5Gj30/qjbiZmRnmCQB9ELABJJ5lWdoP+qQF\n" +
            "BCSbZVl925LjWr1elc/npdPp+K7Nzs5q7c5xFZf91yLBAVu90afeDABWdbtdufTSS33XTjzxRLnl\n" +
            "llvkhS98YUSrOso0Te00hfXH4gF4EgEbQOIFVa/Z94hRymazfc9cjlO7cj9J3mcZtP86TlXjOK0F\n" +
            "8fWud71L29aUzWbl1ltvjTxcr65FbRW3bTuRMxuAYSNgA0g00zSpXiMW8vm8tNtt37VsNpuYmz3q\n" +
            "m/ukvHmO0/5rtTq9Wr1WuxvYh41VKysr8ra3vU0+97nP+a4//elPl9tuu03OOuusiFamq9VqgScP\n" +
            "JG1mAzBsBGwAieV5nla9np6eTkygQfqoN3s8z+tb2Y6bpL55jsv+6yCr1Wuq2AiysrIizWZTrrji\n" +
            "Ct/1k08+Wb7xjW/I3r17I1pZf5ZlaTMbaBUH/AjYABLLNE3fm/9MJqPtJQVGxfM87XguEX0Cb5wF\n" +
            "vXmO8/dUnPZfb0S96ZeU/e0Ynl//+tfy5je/Wa666irf9Wc961nyzW9+U57znOdEtLKNBc1s6PV6\n" +
            "dGUA6xCwASSS53kyOzvru9bpdKgUITL9KtVBoTuugt48z8/Px/bNc5z2X6uV/vU3KtSAHfeuAAzX\n" +
            "448/Lq9//evli1/8ou/65OSkfOMb35DJycmIVjYYwzC0bQ+tVovnNfAbBGwAiUT1GnGzUSt4UtrE\n" +
            "RZL15jlO+6/VqvRGxwTG8XOJ0Xn9618v+/fv913bu3ev/Md//IeceuqpEa1qa9TOHNd1tTkOwLgi\n" +
            "YANIHNd1qV4jdjaqVMe1AtyP+kbZdd1YDg+M8/7r9dR10SI+nn75y1/KS17yEu2G21lnnSW33Xab\n" +
            "POMZz4hoZVtXLBa1oY4zMzM8twEhYANIIMMwfBWgXC4Xyzf/GB+bVaiT9qazUqlob57jdja267qJ\n" +
            "2H8NiIg89NBDUqlUZGFhwXf9nHPOkVtvvTWRN4iDjvejig0QsAEkjOM4Mj8/77tGuEbU1IDdaDR8\n" +
            "j9VKaxIEvXmu1+uxaW+O0/5rEf0myvp91+oe7MOHD49gRYiL++67T8477zy5/fbbfdfPO+88ufnm\n" +
            "m+XEE0+MaGU7k81mtUAdl9cHIEoEbACJ0u12fY9zuZw0m81oFgP8htoe3ul0tHAap+rvILLZbOA+\n" +
            "y7jc0FJvakT9OqAGi40CNiFkfNxzzz1y9tlny3/+53/6rr/mNa+RgwcPyu7duyNaWThqtdraDcVc\n" +
            "LkcFGxACNoAEsSxLq1ol6QgkpFOv19MG7hWLxVQczdSvVTwOQ9uSsv8a4+u///u/5eyzzxbXdX3X\n" +
            "3/jGN8qBAwfkuOOOi2ZhIbMsS5aXl8V1Xe11DxhHBGwAieB5nla9rlarvKlG5NSwWavVREQPfOqb\n" +
            "7KQIahVvtVqR/nvUmxq5XG7Dqd1xoE5mT+INFwxucXFRzjnnHPmf//kf3/W//uu/lmuuuUaOOSZd\n" +
            "b8GTuIccGJZ0fXcDSC11sFkmk6EVDbGgtoevBuy0yGaz2k0Ez/Mi3Y+tricON9rU7ho18KsBhDbx\n" +
            "9FpYWJA//dM/lZ/+9Ke+6x/4wAfkC1/4gkxMTES0MgCjQMAGEHuO4wQey0UrGqLmOI5242c1YKuB\n" +
            "KqkVbJGjYXF6etp3zXEcratkFDzP0wYddjqdka9jM1T0xtMNN9wgr3zlK+XnP//52rWJiQm57LLL\n" +
            "5CMf+UiEKwMwKgRsALEXNNgsLoOWMN7UGQDrq9dqBTPJAVvkaBdJtVr1XbMsa+SdJGr1Ognt4SL6\n" +
            "oDNaxNNnfn5eqtWq/OpXv1q7tmvXLrnmmmvkPe95T4QrAzBKBGwAscZgM8RZ2tvDVZZlaXuJu92u\n" +
            "9j06TGr1OimfcyaJp9tHPvIRaTab8sQTT6xdO+644+Tf/u3f5I1vfGOEKwMwagRsALHFYDPEmeM4\n" +
            "vqr0+vbwtFrdj53JZHzX6/X6SCqyjuNoYT4u7eFMNR9PKysrcvHFF8uHPvQh3/Xf/u3floMHD8or\n" +
            "XvGKiFYGICoEbACxxWAzxJnaSTEugSqfzwcOPZuamhp6yFa//8vlcmJmMaRpTz6O+tWvfiX1el2u\n" +
            "vPJK3/WTTz5ZbrvtNjnvvPMiWhmAKBGwAcQSg80Qd+PWHr5epVKRffv2+a4NO2QnZbhZP2nbkz/u\n" +
            "HnroIXn5y1+uvQ7kcjm5/fbb5cwzz4xoZQCiRsAGEEsMNkOcqe3hIuMVsEWOhttGo+G7NsyQrYbp\n" +
            "XC43dp9zxMP9998vL37xi7VtAcViUb797W9r58YDGC8EbACxw2AzxJ3aIl2tVsfyWCbLskYSsl3X\n" +
            "1arX3HBDFH70ox/JC1/4Qvn+97/vu14ul+W2226T3/3d341oZQDigoANIFYYbIYkGGSStXqTKK3P\n" +
            "4VGEbDVM53I5aTabofzZYVC/1uqkdRG9RVytfiL+HMeRF73oRXLkyBHf9de//vXyta99TU444YSI\n" +
            "VgYgTgjYAGKl1Wox2AyxRnu4rl/ILpVKO+4+sW07cdXroG6GcexwSJObb75ZzjvvPHnggQd819/5\n" +
            "znfKddddJ095ylMiWhmAuCFgA4iNXq+ntd4y2AxxowbGcW0PVwWFbJGjN81arda2/kzP87TfWygU\n" +
            "YlW9RvpdffXVcv7558svfvEL3/WPfOQj8tnPfjaiVQGIKwI2gFjo90Y67pUqjJ9Bp4ePS4v4epZl\n" +
            "yfT0dOD1qakpX3fKILrdrtYtwDwGjNLHPvYxufDCC+XXv/712rWJiQmxLEs+8IEPRLgyAHFFwAYQ\n" +
            "C2pruAhvpBE/tIdvzjAM2b9/v2QyGd9127ZlcnJSu/Gw0Z+jvgZMT09re5mTpFwu+x4P+rnA6K2s\n" +
            "rMi73vUuLUQ/5SlPkeuvvz6wWwMARAjYAGIgqDU86W+kkU5q4Gs0Gn3bw9VBSOPURl6r1cS2be24\n" +
            "otXhZzMzMxtWs7vdrszMzPiu0dGCUXnkkUekXq/L5z73Od/13bt3y0033SSve93rIloZgCTYFfUC\n" +
            "AIw313VpDUdiDNoeLiJapXvcbhgVi0VxHEdqtZo2MdswDDFNU5rNphSLxbU5C47jiGma2ucuk8nQ\n" +
            "0YKRuO++++T888+XxcVF3/VsNiu33HKLlEqliFYGICkI2AAiFTQ1XK1mA3HQ6/V8wS+TyfQN2Orx\n" +
            "VGold1xks1mxbVsMw9Aq0p7nDXRCQCaTEdu2Y32DYtCbKWoXw1b3pGO4fvjDH8pLX/pSuffee33X\n" +
            "TznlFLnlllvkjDPOiGhlAJKEFnEAkTFNU9uDaBgGU8MRS+qNn42q12pwGvfntGEYsrCwsOUbDblc\n" +
            "LvbhWkQP2P22A6j/jrDOCcfO3XzzzfLCF75QC9dnnHGGfOc73yFcAxgYARtAJFzX1Spa5XJZOp1O\n" +
            "RCsCNraV9nA1OI17wBY5OkXdcRyZm5sbKGi3221xHCf24RrJNzc3J6985Svl4Ycf9l1/2cteJt/+\n" +
            "9rfl1FNPjWhlAJKIFnEAkQhqDWePJeKq1+tpz1cq2FuXzWal2WxKs9mUXq+3NpV9tQKczWalVqtJ\n" +
            "pVLhc4ahe+KJJ6TdbsunP/1p7WOtVkv++Z//WY45hloUgK0hYAMYOVrDkTRbaQ8X0Y9fogqrq9Vq\n" +
            "HHGGyDz88MNSr9fl5ptv9l0/5phj5J/+6Z/opgKwbQRsACPlOA6t4UgctT18s+erekQXN48gwh7s\n" +
            "uLj33nvlpS99qfzwhz/0XT/hhBPkwIED8rKXvSyilQFIAwI2gJFiajiSxrIs33M2l8ttWJH2PG/s\n" +
            "j+hCMKaIR29xcVHOP/98ue+++3zXTz31VLnpppvk+c9/fkQrA5AWbCwBMDKGYWgVG8uy+k7cBeJg\n" +
            "q+3h6nO8XC6HviYAW/eVr3xFzj33XC1cP//5z5fFxUXCNYBQELABjERQa3i1WmUPJmLN8zytPbzZ\n" +
            "bG74e9h/DcTPxz/+cXnNa14jjzzyiO/6BRdcIN/61rfk5JNPjmhlANKGgA1g6DzPk3q97rvG1HAk\n" +
            "gVq93qw9XISAjf7Ubh11rz7C9/jjj8uFF14ol1xyiaysrPg+9r73vU9uuOEGOeGEEyJaHYA0Yg82\n" +
            "gKFrtVranlRaw5EEs7OzvsebVa9FRA4fPux7TMDGKvW5oL4uIlw/+clPpFqtyu233+67fuyxx8oV\n" +
            "V1whrVYropUBSDMCNoChsixLqwK2221awxF7rutq+6k3C9iu62qDqwjYwOjdfvvtUq1W5Sc/+Ynv\n" +
            "+oknnij/+q//ymwEAENDiziAoXFdV7rdru9aoVAQ0zQjWhEwOPV5Wi6XNz1uiwFnQPRM05TzzjtP\n" +
            "C9ennXaa3HHHHXxfAhgqKtgAhqZer2tHcrHvGkkxPz/vezxIe7gasKleA6Pzy1/+Ut761rfK9ddf\n" +
            "r32sXC7Ll770JTnppJMiWBmAcUIFG8BQdDodLWyYpkngQCKoZ19nMpmBAjYDzrCZTCbje8xZ2OFY\n" +
            "WlqSF7zgBYHh+v3vf7/ccssthGsAI0HABhA627a14VDVanWggALEgTo3YNDnrjrgrFKphLQipIV6\n" +
            "00W9EYmtu/HGG6VQKMgPfvAD3/Xdu3fLV77yFfn4xz8uxxzDW14Ao8GrDYBQBR3JlcvlaA1HYriu\n" +
            "u+Wzr1d/n1r13mzPNoDte+KJJ+SSSy6RV7/61fLQQw/5Pvac5zxHFhcX5VWvelVEqwMwrtiDDSBU\n" +
            "6r5rkaPVQI7kQlKoN4MKhcJArd7svwZG54EHHpDXve51cujQIe1jr33ta+Waa66R3bt3R7AyAOOO\n" +
            "CjaA0Jimqe1BnZ6eJmggUdThZp1OZ6Dfpz73aQ8HhmNxcVHOOussLVwfe+yx8slPflIOHDhAuAYQ\n" +
            "GSrYAELhOI52JFe5XBbDMKJZELANtm2L67q+a4Oe2a62lXNjCYNgyNnWfP7zn5f3vve98thjj/mu\n" +
            "n3TSSfLlL39Zzj333IhWBgBHUcEGsGNB+645kgtJpD5nG43GQNsbXNfVgjkVbARRnxcMORvMo48+\n" +
            "Km95y1vkHe94hxauS6WS3HnnnYRrALFAwAawY91uVwsXlmUx4AmJ4nnets6+FtGnjlerVeYOACFx\n" +
            "XVde/OIXyzXXXKN97N3vfrd897vflWc+85kRrAwAdARsADtiWZZW9Wu32wO31QJxoT6Pc7ncwFVo\n" +
            "NWBTvQbC0ev15Mwzz5TFxUXf9eOOO06uvvpq+fSnPx3RygAgGHuwAWyb67ravutCocC+ayTSdoeb\n" +
            "eZ6nDVviBhOwM48++qi8973vlS984Qvax571rGfJDTfcIGeeeWYEKwOAjRGwAWybeiTX6r5rWmOR\n" +
            "NI7jaHthBw3JavW6UCiwPQLYgbvvvlvq9bp8//vf1z72kpe8RK6//nrZs2dPBCsDgM3RIg5gWzqd\n" +
            "jhZIDMNgcjISyTRN3+NqtTpwSOZ4LiA81113nRSLRS1cH3vssTIzMyNf+9rXCNcAYo0KNoAts21b\n" +
            "Zmdnfdeq1erALbVA3KhHbA063GynvxfjR+3w4Ziuox555BF5xzveoW3VEBH5vd/7Pbn++uvlT/7k\n" +
            "TyJYGQBsDQEbwJYEHcmVy+U4kguJZVmWttVh0PZw27a130sXBzaiPj84pkvkrrvukmq1KnfddZf2\n" +
            "sampKbnuuuvkd37ndyJYGQBsHS3iALak1WppFRf2XSPJ1D3UW6lAq7+X4WbA1lx22WVSLBa1cL1r\n" +
            "1y752Mc+JgcPHiRcA0gUKtgABmaaphYopqen2XOKxHJdN9T2cAI2MJj77rtP3vzmN8vBgwe1j51y\n" +
            "yinypS99Sc4555wIVgYAO0MFG8BAHMfRjuQql8scyYVEC5oAPmiLt+u64rqu7xo3m4DNffWrX5W9\n" +
            "e/cGhutXvOIV8v3vf59wDSCxCNgANuV5nrRaLd+11SO5gCRTh/XtpD28Wq2yVQLYwC9+8Qt5+9vf\n" +
            "Lq961avkpz/9qe9jT33qU+VTn/qU3HTTTUwJB5BotIgD2FS329UG8ViWxVm/SDTHcbQK9FYCtjrt\n" +
            "mOo10N/i4qL8xV/8hfz4xz/WPnbmmWfKtddeK8997nMjWBkAhIsKNoAN9Xo9rVLdaDTYa4rECzr7\n" +
            "etAKtOu62k0nvicA3RNPPCEf/ehH5eyzz9bC9cTEhPzd3/2d3HHHHYRrAKlBBRtAX67raq3hhUJB\n" +
            "CyZAEu1kuFlQOKejA4NQOx0OHToUzUJGwHVdeeMb3yjf+ta3tI894xnPkGuvvVb+7M/+LIKVAcDw\n" +
            "UMEG0Fe9XudILqSSevZ1LpfbUgWa6eFYT725om49GDcrKyty2WWXyfOe97zAcP26171OfvCDHxCu\n" +
            "AaQSFWwAgQzD0Fpg9+3bN/CEZSDOdnJ+tW3bvgCVyWQI2GOOgP2ke+65R970pjfJbbfdpn3sxBNP\n" +
            "lMsuu0ze+ta3RrAyABgNKtgANLZty8zMjO9atVqVTqcT0YqA8JfhQ7MAABhMSURBVASdfb2V57Y6\n" +
            "k6BWq9HVAYjIF77wBdm7d29guD7vvPPke9/7HuEaQOoRsAH4eJ4n9Xrdd40juZAmQWdfD7p/2vM8\n" +
            "2sMBxb333isvf/nL5e1vf7s8/PDDvo8df/zxYpqm3HrrrXLaaadFtEIAGB1axAH4tFotbd91r9ej\n" +
            "QofUUM++3kr1utfr7WjvNpA28/Pz0m635cEHH9Q+9oIXvEC++MUvyrOf/ewIVgYA0aCCDWCNaZpa\n" +
            "dW96eprzfZEaQWdfbyUgq+F8K5PHgTS5//775YILLpBms6mF69/6rd+Sj370o3L77bcTrgGMHQI2\n" +
            "ABE5GjzUfdeFQkEMw4hmQcAQqMdrNRqNgbszHMfRBv8RsLEduVzO9zhpQ9GuvvpqOeOMM+TGG2/U\n" +
            "PlYoFOTOO++USy65RI45hreZAMYPr3wAxPM8rTU8k8lo1Wwg6Xayf5qzr9GP+jw4cuTIln59UgL2\n" +
            "//7v/8oFF1wgF154oTzwwAO+j+3atUv+4R/+Qb7zne/I6aefHtEKASB67MEGEHgkl2VZhAekyk72\n" +
            "TwcNN6N6jVVJDcxbcdVVV0mn05Hl5WXtY6effrpce+21UigUIlgZAMQLFWxgzPV6PW1faaPRYHAT\n" +
            "UkftyNjKbAHLshhuhrG0WrVuNBpauN61a5dccsklcueddxKuAeA3qGADY8x1XWm1Wr5rhUJBa4UF\n" +
            "0uDQoUO+xww3AzZmWZZ0u13tZAkRkWKxKFdddZWceeaZEawMAOKLCjYwxoKO5LIsiyO5kDrq9PBM\n" +
            "JjNwwLYsS/u9WznaC0iae++9Vy644ILAnxHHH3+8fOITn5A77riDcA0AAahgA2PKMAyxbdt3bd++\n" +
            "fVIsFqNZEDBElmX5Hm+lPVytXtdqNW5CIbWuvPJKed/73hd4rvWf/umfimVZ8vu///sRrAwAkoEK\n" +
            "NjCGbNvWjuQql8tU5ZBa220Pt21bGwDI0XVII9d15aUvfalcfPHFWrjOZDLy+c9/Xr7+9a8TrgFg\n" +
            "EwRsYMysHsm1HkdyIc1c19VC8qABW70R1Wg0mK6PQEk92/qxxx6TmZkZOeOMM+SWW27RPv7qV79a\n" +
            "fvCDH8jb3va2CFYHAMlDwAbGTKvV0t749Xo9Wl6RWurNo2q1OtDz3bZtbRsFw83QTxKP6vr6178u\n" +
            "e/fuFcMw5NFHH/V97OSTT5YvfvGLcsMNN8gpp5wS0QoBIHkI2MAYMU1TCxvtdntL+1GBpNnu8VxB\n" +
            "2yj4XkEa3H///fKWt7xFyuWy/OhHP9I+ftFFF8kPf/hD+cu//MsIVgcAycaQM2BMOI6jBQaO5ELa\n" +
            "eZ63rf3XQdVr9l4j6VZWVuSzn/2sfPCDHwwcYnb66afLlVdeKeeee24EqwOAdCBgA2NCPW6FfdcY\n" +
            "B+pzvFAoDLSHmuo10ubOO++UVqsl3/3ud7WPnXDCCTI9PS3ve9/7ZNcu3hoCwE7wKgqMgU6now15\n" +
            "Mk2TYU1IPTVgU73GsKj7+uOyB/vhhx+WD37wg/KZz3xGfv3rX2sff+UrXylXXHGFnHbaaRGsDgDS\n" +
            "hz3YQMr1ej3tHN9Go8GwJoyF7bSHU73GdhSLRd/jOATs6667Tk4//XT51Kc+pYXrZz3rWdLr9eSr\n" +
            "X/0q4RoAQkQFG0ixoCO5crkc+64xFnq9nm9bRC6X00KQyrIsqtdIPNd15eKLLw48dmvXrl3S7XbF\n" +
            "MAw54YQTIlgdAKQbARtIsXq97gsYIhzJhfGxnfZwtXpdrVapXiMxHnvsMfnEJz4hH/3oR+WRRx7R\n" +
            "Pv6iF71I5ubmZO/evRGsDgDGAwEbSCnDMLRK3L59+zat4AFpobaHbxaUDcPQ2nrp9kBSfP3rX5eL\n" +
            "Lroo8Nitpz/96fKJT3xCLrroIpmYmIhgdQAwPtiDDaRQ0JFc5XJZOp1ORCsCRst1XS0sb1TB9jxP\n" +
            "m1XQbrcZBIiBqTdw1Bucw3L//ffLhRdeGHim9cTEhLRaLbnrrrvk4osvJlwDwAgQsIGU8TxP6vW6\n" +
            "7xpHcmHcqOGmXC5v+Os7nY52jB17rzEsYYTxlZUVufzyy+UP//AP5eqrr9Y+fvrpp8u///u/y5VX\n" +
            "XilPf/rTt7lSAMBW0SIOpEyr1dIqd5Zlse8aY2Ur+68dx5H5+XnfNcMw+J5BbG12pvWHP/xh+du/\n" +
            "/VvOtAaACPDKC6SIZVlasGi32wMNdwLSZCv7r7vdru9xLpdjOwW2TN1OcPjw4dD/jgceeEA++MEP\n" +
            "yhVXXMGZ1gAQU7SIAynhOI4WFAqFAkOaMHYcx9HavfsN9ws6lsuyrCGuDmmlBmz1BIedePzxx2Xf\n" +
            "vn3yB3/wB3L55Zdr4fq0006T/fv3c6Y1AMQAFWwgJVqtlhYqCAoYR2pg7le99jxPuynFsVyIm4MH\n" +
            "D8o73/lOufvuu7WP7dq1S9rttlx66aWcaQ0AMUEFG0iBTqcjjuP4rpmmyZFcGEuDBmzDMLSbUnR8\n" +
            "YCdyuZzvsfq6vBV33323XHDBBfKyl70sMFy/6EUvksOHD8s//uM/Eq4BIEYI2EDC9Xo97XiharUq\n" +
            "zWYzmgUBEVP3vgYFbNu2te+bTqfDsVzYkTDaxB988EHpdrvyvOc9T2688Ubt46eccopYliXf/OY3\n" +
            "Ze/evdtdKgBgSGgRBxLM8zxptVq+a7lcjtZwjC3P87Qp+monR7/vG47lQpSeeOIJ+fznPy8f/vCH\n" +
            "5f/+7/+0jx933HHS7XblQx/6kOzevTuCFQIABkEFG0iwer2uVUh6vR7HC2FsDXL+tWmagUfZATul\n" +
            "3swZtEXcdV0566yz5F3veldguK7VanLXXXfJxz72McI1AMQcFWwgoQzD0MLEvn372HeNsaYGGrU9\n" +
            "3HEcmZmZ8V1rt9sMNkMo1Jubg7aIq+ewrzrjjDPk8ssvD7xRBACIJyrYQAIFhYRyuczZvRh76k2n\n" +
            "9TecPM+Ter3u+zit4QiTGrDVTolVjz322IZ/zkknnSSXXXaZfO973yNcA0DCUMEGEiYoJGQyGen1\n" +
            "ehGtCIiPI0eO+B6vD9iGYQS2hrOlAmFRO4jU59vKyopYliWXXXZZ4O8/9thj5R3veIdceumlctJJ\n" +
            "Jw1rmQCAISJgAwnTarW0N23suwaOUr83Vqc6B03bpzUcw/bggw+u/f9vfetb8u53v1vuuOOOwF9b\n" +
            "Lpfl8ssvlzPOOGNUywMADMHEysrKStSLADAY0zSl2+36rrXbbc7uBeTo1olSqbT2uFAoiOM44nme\n" +
            "TE5O+vbDFgoFsW2bG1MI3cTEhO/xPffcI3//938v//Iv/9L397zhDW+Qa6+9dthLAwCMABVsICGC\n" +
            "9l0XCgXCNfAb6kCp1ep1q9XSPkZrOEbl9NNPl1/84hcb/prnPve5I1oNAGDYGHIGJMDqub3rQwL7\n" +
            "rgG/oAFnpmlq3yfT09NM28fQFAoF32M1XE9MTMhZZ501yiUBAEaIgA0kgGEY2vFDpmmuVegA6A4f\n" +
            "PqxtqSiXy0wNx9A4jiNLS0t9P3722WfLt7/9bW1QJQAgPQjYQMwFDWdqNBrSbDajWRCQEGrlOpPJ\n" +
            "iGVZ0SwGqXbPPffIm970JvmjP/oj+dnPfqZ9/JRTTpH5+Xn5xje+IS94wQsiWCEAYFTYgw3EmOu6\n" +
            "0mq1fNdyuRz7roEAm7V9W5ZF1wdC9bOf/Uz+3//7f3LZZZfJo48+Gvhr/viP/1hs25bdu3ePeHUA\n" +
            "gCgQsIEYCxrOxJFcQLCNjtxqNBpSq9VGtxik2uOPPy6f/exn5dJLL5Wf/vSnG/7a3bt3E64BYIzQ\n" +
            "Ig7ElGEY2tCmffv2MZwJ6CObzUq1WtWuM20fYfrSl74ke/fulXa7HRiun/3sZ/seHzlyZFRLAwDE\n" +
            "AAEbiCHbtrUjucrlsnQ6nYhWBCSDZVmSyWTWHnPeNcLiOI6cc8458ud//udy9913ax9/5jOfKXNz\n" +
            "c/Jf//Vf/7+9e4ttsv7jOP7Zf0NQh21UxJiYFcIQJ7GrxOAFS1nkEIWtLWiiXuBmiGZGszZMY0zm\n" +
            "6m6Mi7gOdXEaXWeCpxnpXCDEeCjJLiAj7FHZWOK2VOTGgFBDvJDT/hf84e+zZydG22dr36+7/n5P\n" +
            "1u9V83z2O3xN44lEIkMVAgBmAwI2MMtcacn1b7TkAqbH6XTKMAw1Nzerr69PhmEQrnFdfv/9dz31\n" +
            "1FN64IEHdOjQIct8YWGhGhsbNTQ0pKqqKuXl5amoqMj0zNguEACA7EXABmaZ6upqy4oH566B6XO5\n" +
            "XAoGgxynwHU5e/asXnnlFRUXF+uzzz7T6OioaT4/P1/PPvusRkZGVF9frwULFlydG3uZHgEbAHIH\n" +
            "ARuYRSKRiGWluqGhYdLLmwAAqXPp0iW1tbVp2bJlevPNN8e9HfyRRx7RwMCA2tratGjRIsv82N9s\n" +
            "tokDQO7gFnFgljAMw3Lu2u12KxwO21MQAOSYAwcOqKamRseOHRt3fuXKlXr33Xfl9Xon/Ttjd0+M\n" +
            "vbASAJC9WMEGZoEr567/3ZKLc9cAkBnDw8PatGmT1q5dO264vuuuu/TRRx/p559/njJcS9Yt4j/9\n" +
            "9NOk86xwA0D2IGADs0AoFLKc0YtGo5aXMABA6pw5c0YvvPCCVqxYoX379lnmb7rpJjU0NGhoaEjP\n" +
            "PPOM8vLypvV3x65gJ5NJU4gmYANA9iJgAzaLxWKKRqOmsaefflp+v9+eggAgy50/f15vv/22li5d\n" +
            "qvfee08XLlwwzefl5Wnbtm0aGRlROBzWjTfeeM3fMXalm4vOACA3ELABGyUSCUtLLrfbrUgkYlNF\n" +
            "AJDd9uzZo5KSEu3YscN0LOeK1atX68iRI+ro6NDixYtn/D2cwwaA3ETABmwUCAQsL3jRaJSWXACQ\n" +
            "Yv39/Vq7dq22bNmioaEhy/zSpUvV2dmpgwcPpqTF29ibxA8cOHDdfxMAMPsRsAGbhMNhy5bB5uZm\n" +
            "evcCQAqdOnVKzz33nO6///5xQ67D4VBTU5MGBwf12GOPpex7xwZswzDGXTEHAGQXAjZgg3g8bmnJ\n" +
            "5fP5FAwGbaoIALLL+fPntXPnTi1btkwffPCBLl26ZJovKChQTU2NhoeH9dJLL2nevHkp/X6n0ym3\n" +
            "220aY5s4AGQ/AjaQYclkUoFAwDTmcDgsF50BAGbmm2++0X333ae6ujr99ddflvmHH35Yv/zyi1pb\n" +
            "W3XbbbelrY6xq9gEbADIfgRsIMPG9ruWLt8kzrlrALg+g4ODWrdunXw+n3799VfL/PLly9Xd3a3v\n" +
            "vvtOK1asSHs9YwN2V1eXJFl+78f7JwAAYG7KGx0dHbW7CCBXRCIRhUIh01hDQ4PC4bA9BQFAFjh9\n" +
            "+rTq6+vV1tamixcvWuadTqdee+01vfjiiyooKMhobWN7Z/f19am0tNQyzusYAGQHVrCBDDEMwxKu\n" +
            "3W434RoAZujixYvatWuXli1bptbWVku4zs/Pv3rOOhQKZTxcS5fv1/i3WCyW8RoAAJlDwAYyIJlM\n" +
            "WvpdOxwOXrQAYIa+//57rVy5UrW1tTpz5oxl3uv16ujRo2ptbdWtt95qQ4WX+f1+0+cr28QBANmJ\n" +
            "gA1kQCgUsrTkikajcrlc9hQEAHPUyMiIKisrtW7dOg0ODlrmi4uL1dXVpXg8npFz1lMZG7ANw1Ai\n" +
            "kbCnGABA2hGwgTSLxWKWG8Jra2stL10AgIn9/fffevnll3Xvvfequ7vbMr9w4UI1NTWpv79flZWV\n" +
            "NlQ4PqfTadkmHolEbKoGAJBuXHIGpFEikZDH4zHdGu52uxWPx7k1HACmYXR0VO3t7Xr11Vf1xx9/\n" +
            "WObz8vK0bds2NTU16Y477rChwqlFo1HTMSGn0ymHw6Hffvvt6tiVy88AAHMbARtII4/HY9oa7nA4\n" +
            "FI/HeYkCgGk4dOiQtm/frqNHj447v2rVKrW1tWnVqlUZruzaOZ3OSdtx/fjjj5a2XgCAuYct4kCa\n" +
            "BINBy7nrcDhMuAaAKSQSCW3ZskUPPfTQuOF68eLF+vjjj9Xb2zsnwrVkPYsNAMhOBGwgDeLxuFpa\n" +
            "WkxjPp9PwWDQpooAYPY7e/as6urqdM8992jPnj2W+Xnz5mnHjh0aHh5WdXW1pZf0bMbvPwDkBgI2\n" +
            "kGLJZFKBQMA0VlRUZLnoDADwf7t27ZLL5dLOnTt17tw5y/zmzZvV39+vt956SzfffLMNFV6f0tJS\n" +
            "ud3uCee5WRwAsgMBG0ixQCBgutRMunzBDZeaAYDVvn37VFJSotraWp0+fdoyv3z5csXjcXV3d6u4\n" +
            "uNiGClNnslVsAjYAZAcCNpBCkUhE8XjcNNbQ0MDFNQAwRk9Pj8rKyrRp0yYdO3bMMr9o0SK1trZq\n" +
            "YGBAXq/XhgpTr6qqSkVFRXaXAQBIIwI2kCKGYSgUCpnGvF6vwuGwPQUBwCx08OBBrV+/XmVlZerp\n" +
            "6bHMz58/X3V1dRoeHlZNTY3y8/NtqDJ9OIsNANmNNl1ACiSTSXk8HtMWP4fDIcMw5HK5bKsLAGaL\n" +
            "w4cPq76+Xvv375/wma1bt6q5uVl33313BivLrGQyKZfLZWnZ5fV6LTugAABzDyvYQAqEQiHL+blo\n" +
            "NEq4BpDz+vr6VFFRoQcffHDCcL1+/Xr19vbqq6++yupwLV3uh80qNgBkL1awgesUjUZVXV1tGqut\n" +
            "rVUkErGpIgCw3/79+9Xc3Kxvv/12wmfWrFmjN954Q2vWrMlgZfabaBWbVzIAmPsI2MB1MAxD5eXl\n" +
            "plvD3W63DMOwsSoAsMc///yjTz75RJFIRAMDAxM+t3r1ajU2NmrDhg0ZrG52GfvPWbaIA0B2KLC7\n" +
            "AGAuq66uNoVrh8NBv2sAOefkyZN655139P777+vkyZMTPldaWqrGxkZVVFRksLrZqaqqSolEQpFI\n" +
            "RE6nkwsxASBLsIINzFAwGFRLS4tprL29XVVVVfYUBAAZdOHCBe3du1cdHR3au3evzp07N+GzJSUl\n" +
            "ev3117V161bl5eVlsEoAADKLgA3MQCwWUyAQMI35fD7FYjGbKgKAzDhy5Ig6Ojr06aef6tSpU5M+\n" +
            "W15ermAwqIqKCoI1ACAnELCBa5RMJrVkyRLT1vCioiIZhiGn02ljZQCQHidOnNDu3bsVjUY1ODg4\n" +
            "5fPbt29XKBRSSUlJBqoDAGD24Aw2cI0CgYApXEuXV7QJ1wCyyfHjx/XFF1+os7NTvb29Uz5/5513\n" +
            "qqamRs8//7xuv/32DFQIAMDsQ8AGrkE4HLbc8trQ0KDS0lJ7CgKAFLoSqr/88ksdPnx4yucLCwvl\n" +
            "9/v1xBNPaOPGjSoo4LUCAJDb2CIOTJNhGPJ4PKYx2qoAmOuOHz+uzz//XJ2dndMK1fPnz9ejjz6q\n" +
            "J598UhUVFVqwYEEGqgQAYG4gYAPTkEwm5fF4lEgkro45HA4lEgm2hgOYc/788099+OGH+vrrr6e1\n" +
            "/VvS1VDt8/m0cOHCNFcIAMDcxF4uYBqqq6tN4VqSotEo4RrAnDMwMKCNGzfqxIkTUz57JVRXVlbq\n" +
            "lltuyUB1AADMbQRsYArRaNTSfqu2tlZ+v9+migBg5n744YcJw/UNN9ygDRs26PHHH5ff7ydUAwBw\n" +
            "jdgiDkzCMAyVl5ebbg13u90yDMPGqgBg5np6elRWVmYa27x5M6EaAIAUIGADk/B4PKYw7XA4FI/H\n" +
            "uTUcwJy2e/dudXV1qaKiQoFAQIWFhXaXBABAViBgAxMIBoNqaWkxjbW3t6uqqsqeggAAAADMagRs\n" +
            "YByxWEyBQMA05vP5LGexAQAAAOAKAjYwRjKZ1JIlS0znrouKimQYBreGAwAAAJjQf+wuAJhtAoGA\n" +
            "KVxLl1e0CdcAAAAAJkPABv4lEokoHo+bxhoaGrjUDAAAAMCU2CIO/I9hGPJ4PKYxr9drCdwAAAAA\n" +
            "MB4CNqDL5649Ho8SicTVMYfDoUQiwdZwAAAAANPCFnFAUigUMoVrSYpGo4RrAAAAANNGwEbOi8Vi\n" +
            "ikajprHa2lr5/X57CgIAAAAwJ7FFHDktkUjI4/GYbg13u92Kx+OsXgMAAAC4JqxgI6dVV1dbWnKx\n" +
            "NRwAAADATBCwkbPC4bDlhvDm5mZacgEAAACYEbaIIyfRkgsAAABAqhGwkXNoyQUAAAAgHdgijpxD\n" +
            "Sy4AAAAA6UDARk6hJRcAAACAdGGLOHIGLbkAAAAApBMr2MgZtOQCAAAAkE4EbOSESCRCSy4AAAAA\n" +
            "acUWcWQ9WnIBAAAAyAQCNrKex+ORYRhXP9OSCwAAAEA6sEUcWc0wDFO4ljh3DQAAACA9CNjIai6X\n" +
            "S0VFRVc/05ILAAAAQLqwRRxZzzAMRSIRuVwuhcNhu8sBAAAAkKUI2AAAAAAApABbxAEAAAAASAEC\n" +
            "NgAAAAAAKUDABgAAAAAgBQjYAAAAAACkAAEbAAAAAIAUIGADAAAAAJACBGwAAAAAAFLgv3napP1M\n" +
            "y+aTAAAAAElFTkSuQmCC\n" +
            "    ";
}

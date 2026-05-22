from pathlib import Path
import re

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import inch
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, PageBreak

ROOT = Path(__file__).resolve().parent
SOURCE = ROOT / "PROJECT_REPORT.md"
OUTPUT = ROOT / "PROJECT_REPORT.pdf"

styles = getSampleStyleSheet()
styles.add(ParagraphStyle(
    name="ReportTitle",
    parent=styles["Title"],
    fontName="Helvetica-Bold",
    fontSize=20,
    leading=24,
    alignment=TA_CENTER,
    textColor=colors.HexColor("#B8326A"),
    spaceAfter=14,
))
styles.add(ParagraphStyle(
    name="ReportHeading",
    parent=styles["Heading1"],
    fontName="Helvetica-Bold",
    fontSize=14,
    leading=18,
    textColor=colors.HexColor("#111111"),
    spaceBefore=10,
    spaceAfter=6,
))
styles.add(ParagraphStyle(
    name="ReportBody",
    parent=styles["BodyText"],
    fontName="Helvetica",
    fontSize=10.5,
    leading=14,
    alignment=TA_LEFT,
    spaceAfter=8,
))
styles.add(ParagraphStyle(
    name="ReportBullet",
    parent=styles["BodyText"],
    fontName="Helvetica",
    fontSize=10.5,
    leading=14,
    leftIndent=16,
    bulletIndent=0,
    spaceAfter=4,
))


def md_to_para(text: str) -> str:
    text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    text = re.sub(r"`([^`]+)`", r"<font name='Helvetica-Bold'>\1</font>", text)
    text = text.replace("**", "")
    return text


def build_story():
    story = []
    lines = SOURCE.read_text(encoding="utf-8").splitlines()
    in_table = False
    table_buffer = []

    for line in lines:
        stripped = line.strip()
        if not stripped:
            story.append(Spacer(1, 0.12 * inch))
            in_table = False
            table_buffer = []
            continue

        if stripped.startswith("# "):
            story.append(Paragraph(md_to_para(stripped[2:]), styles["ReportTitle"]))
            continue

        if stripped.startswith("## "):
            story.append(Paragraph(md_to_para(stripped[3:]), styles["ReportHeading"]))
            continue

        if stripped.startswith("### "):
            story.append(Paragraph(md_to_para(stripped[4:]), styles["Heading3"]))
            continue

        if stripped.startswith("| ") and stripped.endswith("|"):
            in_table = True
            table_buffer.append(stripped)
            continue

        if in_table:
            # Render table rows as bullet-style lines for portability.
            cells = [c.strip() for c in stripped.strip("|").split("|")]
            if len(cells) >= 3 and not set(cells[1]).issubset({"-", ":", " "}):
                left = md_to_para(cells[0])
                middle = md_to_para(cells[1])
                right = md_to_para(cells[2])
                story.append(Paragraph(f"<b>{left}</b>: {middle} - {right}", styles["ReportBody"]))
            continue

        if stripped.startswith("- "):
            story.append(Paragraph(md_to_para(stripped[2:]), styles["ReportBullet"], bulletText="•"))
            continue

        if re.match(r"^\d+\. ", stripped):
            story.append(Paragraph(md_to_para(stripped), styles["ReportBody"]))
            continue

        story.append(Paragraph(md_to_para(stripped), styles["ReportBody"]))

    return story


def add_page_number(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 9)
    canvas.setFillColor(colors.HexColor("#666666"))
    canvas.drawRightString(A4[0] - 0.7 * inch, 0.5 * inch, f"Page {doc.page}")
    canvas.restoreState()


if __name__ == "__main__":
    doc = SimpleDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        rightMargin=0.8 * inch,
        leftMargin=0.8 * inch,
        topMargin=0.8 * inch,
        bottomMargin=0.8 * inch,
        title="Music Player App Project Report",
        author="GitHub Copilot",
    )
    story = build_story()
    doc.build(story, onFirstPage=add_page_number, onLaterPages=add_page_number)
    print(f"Created {OUTPUT}")

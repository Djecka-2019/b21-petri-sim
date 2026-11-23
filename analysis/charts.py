import csv
import sys
from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import matplotlib.ticker as mt
import numpy as np

BLUE = "#2a6fb0"
GRAY = "#888888"
RED = "#d62728"

plt.rcParams.update({
    "font.family": "serif",
    "font.serif": ["Times New Roman", "Liberation Serif", "DejaVu Serif"],
    "font.size": 13,
    "axes.spines.top": False,
    "axes.spines.right": False,
    "axes.edgecolor": "#555555",
    "axes.grid": True,
    "grid.color": "#dddddd",
    "grid.linewidth": 0.6,
})


def comma(digits=None):
    if digits is None:
        return mt.FuncFormatter(lambda v, p: f"{v:g}".replace(".", ","))
    return mt.FuncFormatter(lambda v, p: f"{v:.{digits}f}".replace(".", ","))


def read_text(path):
    raw = Path(path).read_bytes()
    if raw.startswith((b"\xff\xfe", b"\xfe\xff")):
        return raw.decode("utf-16")
    return raw.decode("utf-8-sig")


def read_csv(path):
    lines = [line for line in read_text(path).splitlines() if line.strip() and not line.startswith("#")]
    return list(csv.DictReader(lines, delimiter=";"))


def to_matrix(rows):
    xs = sorted({float(r["t1"]) for r in rows})
    ys = sorted({float(r["t2"]) for r in rows})
    z = np.full((len(ys), len(xs)), np.nan)
    for r in rows:
        z[ys.index(float(r["t2"])), xs.index(float(r["t1"]))] = float(r["E"])
    return xs, ys, z


def transient_chart(data, out):
    rows = read_csv(data / "transient.csv")
    fig, axes = plt.subplots(1, 2, figsize=(12, 4.6), sharey=True)
    panels = (("0", "а) без відкидання перехідного періоду"),
              ("1000", "б) з відкиданням перших 1000 мкс"))
    for ax, (warm_up, title) in zip(axes, panels):
        for run in sorted({r["run"] for r in rows}):
            points = [(float(r["time"]), float(r["E"])) for r in rows
                      if r["warmup"] == warm_up and r["t1"] == "6.0" and r["run"] == run]
            xs, ys = zip(*points)
            ax.plot(xs, ys, color=BLUE, lw=1.4, alpha=0.85, marker="o", ms=3)
        ax.set_xscale("log")
        ax.set_title(title, fontsize=13)
        ax.set_xlabel("Тривалість інтервалу спостереження, мкс")
        ax.yaxis.set_major_formatter(comma(2))
    axes[0].set_ylabel("E, гр. од./мкс")
    axes[0].set_ylim(7.0, 8.9)
    fig.tight_layout()
    fig.savefig(out / "fig4_1.png", dpi=200, facecolor="white")
    plt.close(fig)


def grid_chart(data, out):
    rows = read_csv(data / "grid.csv")
    xs, ys, z = to_matrix(rows)
    step = xs[1] - xs[0]
    base = next(float(r["E"]) for r in rows if float(r["t1"]) == 7 and float(r["t2"]) == 8)
    best = max(rows, key=lambda r: float(r["E"]))
    bx, by = float(best["t1"]), float(best["t2"])

    fig, ax = plt.subplots(figsize=(9, 7.2))
    ax.grid(False)
    im = ax.imshow(z, origin="lower", cmap="Blues", aspect="auto",
                   extent=[xs[0] - step / 2, xs[-1] + step / 2, ys[0] - step / 2, ys[-1] + step / 2])
    ax.contour(xs, ys, z, levels=[base], colors="#333333", linewidths=1.2, linestyles="--")
    ax.plot(bx, by, marker="*", ms=18, color=RED, mec="white")
    ax.annotate(f"максимум сітки\n({bx:.2f}; {by:.2f})".replace(".", ","), (bx, by),
                xytext=(bx + 0.15, by + 1.1), fontsize=12, arrowprops=dict(arrowstyle="->", color="#333333"))
    ax.plot(7, 8, marker="s", ms=10, color="#333333", mec="white")
    ax.annotate("умова завдання\n(7; 8)", (7, 8), xytext=(5.75, 7.25), fontsize=12,
                arrowprops=dict(arrowstyle="->", color="#333333"))
    cb = fig.colorbar(im, ax=ax)
    cb.set_label("E, гр. од./мкс")
    cb.formatter = comma()
    cb.update_ticks()
    ax.xaxis.set_major_formatter(comma())
    ax.yaxis.set_major_formatter(comma())
    ax.set_xlabel("t₁, мкс")
    ax.set_ylabel("t₂, мкс")
    fig.tight_layout()
    fig.savefig(out / "fig4_2.png", dpi=200, facecolor="white")
    plt.close(fig)


def sections_chart(data, out):
    rows = read_csv(data / "grid.csv")
    best = max(rows, key=lambda r: float(r["E"]))
    bx, by = best["t1"], best["t2"]
    along_t1 = sorted((float(r["t1"]), float(r["E"])) for r in rows if r["t2"] == by)
    along_t2 = sorted((float(r["t2"]), float(r["E"])) for r in rows if r["t1"] == bx)
    panels = ((along_t1, "t₁, мкс", 6.0, f"а) t₂ = {float(by):.2f} мкс"),
              (along_t2, "t₂, мкс", 5.0, f"б) t₁ = {float(bx):.2f} мкс"))

    fig, axes = plt.subplots(1, 2, figsize=(12, 4.6), sharey=True)
    for ax, (points, label, arrival, title) in zip(axes, panels):
        xs, ys = zip(*points)
        ax.plot(xs, ys, color=BLUE, lw=2, marker="o", ms=5)
        ax.axvline(arrival, color=GRAY, ls="--", lw=1)
        ax.text(arrival + 0.05, 7.05, "середній інтервал\nнадходження", fontsize=11, color="#444444")
        ax.set_xlabel(label)
        ax.set_title(title.replace(".", ","), fontsize=13)
        ax.xaxis.set_major_formatter(comma())
        ax.yaxis.set_major_formatter(comma(1))
    axes[0].set_ylabel("E, гр. од./мкс")
    fig.tight_layout()
    fig.savefig(out / "fig4_3.png", dpi=200, facecolor="white")
    plt.close(fig)


def fine_chart(data, out):
    rows = read_csv(data / "fine.csv")
    xs, ys, z = to_matrix(rows)
    step = round(xs[1] - xs[0], 6)
    fig, ax = plt.subplots(figsize=(9, 6.4))
    ax.grid(False)
    im = ax.imshow(z, origin="lower", cmap="Blues", aspect="auto",
                   extent=[xs[0] - step / 2, xs[-1] + step / 2, ys[0] - step / 2, ys[-1] + step / 2])
    threshold = np.nanmin(z) + 0.75 * (np.nanmax(z) - np.nanmin(z))
    for i, y in enumerate(ys):
        for j, x in enumerate(xs):
            value = z[i, j]
            ax.text(x, y, f"{value:.3f}"[-3:], ha="center", va="center", fontsize=8,
                    color="white" if value > threshold else "#222222")
    bi, bj = np.unravel_index(np.nanargmax(z), z.shape)
    ax.add_patch(plt.Rectangle((xs[bj] - step / 2, ys[bi] - step / 2), step, step,
                               fill=False, ec=RED, lw=2.5))
    cb = fig.colorbar(im, ax=ax)
    cb.set_label("E, гр. од./мкс")
    cb.formatter = comma(2)
    cb.update_ticks()
    ax.set_xticks(xs)
    ax.set_xticklabels([f"{v:.2f}".replace(".", ",") for v in xs], rotation=45)
    ax.set_yticks(ys)
    ax.set_yticklabels([f"{v:.2f}".replace(".", ",") for v in ys])
    ax.set_xlabel("t₁, мкс")
    ax.set_ylabel("t₂, мкс")
    fig.tight_layout()
    fig.savefig(out / "fig4_4.png", dpi=200, facecolor="white")
    plt.close(fig)


def main():
    here = Path(__file__).resolve().parent
    data = Path(sys.argv[1]) if len(sys.argv) > 1 else here / "data"
    out = Path(sys.argv[2]) if len(sys.argv) > 2 else here / "figures"
    out.mkdir(parents=True, exist_ok=True)
    transient_chart(data, out)
    grid_chart(data, out)
    sections_chart(data, out)
    fine_chart(data, out)
    print(f"Figures saved to {out}")


if __name__ == "__main__":
    main()
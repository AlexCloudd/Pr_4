import tkinter as tk
from datetime import datetime


def update_time() -> None:
    now = datetime.now().strftime("%H:%M:%S")
    time_value.config(text=now)
    root.after(1000, update_time)


root = tk.Tk()
root.title("Docker Python GUI")
root.geometry("360x220")
root.configure(bg="#f3efe6")

title = tk.Label(
    root,
    text="Python GUI in Docker",
    font=("Arial", 20, "bold"),
    bg="#f3efe6",
    fg="#1f3b4d",
)
title.pack(pady=(24, 12))

message = tk.Label(
    root,
    text="This windows application GAS",
    wraplength=300,
    justify="center",
    font=("Arial", 11),
    bg="#f3efe6",
    fg="#334e68",
)
message.pack(pady=8)

time_value = tk.Label(
    root,
    text="--:--:--",
    font=("Consolas", 24, "bold"),
    bg="#f3efe6",
    fg="#0b6e4f",
)
time_value.pack(pady=16)

update_time()
root.mainloop()

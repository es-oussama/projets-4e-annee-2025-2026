"""
Point d'entrée principal du projet.

Usage :
    python -m tumor-segmentation train --synthetic --epochs 10
    python -m tumor-segmentation predict --input image.png
    python -m tumor-segmentation evaluate
    python -m tumor-segmentation serve
"""

import argparse
import sys


def main():
    parser = argparse.ArgumentParser(
        description="Segmentation de Tumeurs Cérébrales par Deep Learning",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Exemples d'utilisation :
  python main.py train --synthetic --epochs 10      Entraîner avec des données synthétiques
  python main.py train --data_dir data/raw --model attention_unet
  python main.py evaluate --model_path checkpoints/best_model.pth
  python main.py predict --input image.png --model_path checkpoints/best_model.pth
  python main.py serve                               Lancer l'interface web Flask
        """
    )

    subparsers = parser.add_subparsers(dest="command", help="Commande à exécuter")

    # --- Train ---
    train_parser = subparsers.add_parser("train", help="Entraîner le modèle")
    train_parser.add_argument("--data_dir", type=str, default="data/raw",
                              help="Chemin vers les données BraTS")
    train_parser.add_argument("--model", type=str, default="unet",
                              choices=["unet", "attention_unet"],
                              help="Architecture du modèle")
    train_parser.add_argument("--epochs", type=int, default=100)
    train_parser.add_argument("--batch_size", type=int, default=4)
    train_parser.add_argument("--lr", type=float, default=1e-4)
    train_parser.add_argument("--synthetic", action="store_true",
                              help="Utiliser des données synthétiques (test)")
    train_parser.add_argument("--resume", type=str, default=None,
                              help="Reprendre depuis un checkpoint")

    # --- Evaluate ---
    eval_parser = subparsers.add_parser("evaluate", help="Évaluer le modèle")
    eval_parser.add_argument("--model_path", type=str,
                             default="checkpoints/best_model.pth")
    eval_parser.add_argument("--model", type=str, default="unet",
                             choices=["unet", "attention_unet"])
    eval_parser.add_argument("--data_dir", type=str, default="data/raw")

    # --- Predict ---
    pred_parser = subparsers.add_parser("predict", help="Prédire sur une image")
    pred_parser.add_argument("--model_path", type=str, required=True)
    pred_parser.add_argument("--input", type=str, required=True,
                             help="Chemin vers l'image d'entrée")
    pred_parser.add_argument("--output_dir", type=str, default="results")
    pred_parser.add_argument("--model", type=str, default="unet",
                             choices=["unet", "attention_unet"])

    # --- Serve ---
    serve_parser = subparsers.add_parser("serve", help="Lancer l'interface web")
    serve_parser.add_argument("--port", type=int, default=5000)
    serve_parser.add_argument("--host", type=str, default="0.0.0.0")
    serve_parser.add_argument("--model_path", type=str,
                              default="checkpoints/best_model.pth")

    # --- Download ---
    dl_parser = subparsers.add_parser("download", help="Télécharger le dataset BraTS")
    dl_parser.add_argument("--dataset", type=str,
                           default="awsaf49/brats20-dataset-training-validation")
    dl_parser.add_argument("--output_dir", type=str, default="data/raw")

    args = parser.parse_args()

    if args.command is None:
        parser.print_help()
        sys.exit(0)

    if args.command == "train":
        from train import main as train_main
        sys.argv = ["train.py"]
        if args.synthetic:
            sys.argv.append("--synthetic")
        sys.argv.extend(["--epochs", str(args.epochs)])
        sys.argv.extend(["--batch_size", str(args.batch_size)])
        sys.argv.extend(["--lr", str(args.lr)])
        sys.argv.extend(["--model", args.model])
        if args.resume:
            sys.argv.extend(["--resume", args.resume])
        if not args.synthetic:
            sys.argv.extend(["--data_dir", args.data_dir])
        train_main()

    elif args.command == "evaluate":
        from evaluate import main as eval_main
        eval_main()

    elif args.command == "predict":
        from predict import predict_single
        predict_single(args.model_path, args.input, args.output_dir, args.model)

    elif args.command == "serve":
        import os
        os.environ["MODEL_PATH"] = args.model_path
        from app import app, load_model_global
        load_model_global()
        print(f"\n🌐 Interface web : http://localhost:{args.port}\n")
        app.run(host=args.host, port=args.port, debug=True)

    elif args.command == "download":
        from download_data import main as dl_main
        sys.argv = ["download_data.py", "--output_dir", args.output_dir,
                     "--dataset", args.dataset]
        dl_main()


if __name__ == "__main__":
    main()

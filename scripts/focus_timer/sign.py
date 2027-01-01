"""Owner-only signing for a reviewed bundle. Run on a trusted machine with JDK 17."""
import argparse
from hashlib import sha256
from pathlib import Path
import shutil
import sys
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile


def check_digest(path, expected):
    if sha256(path.read_bytes()).hexdigest() != expected.replace(":", "").lower():
        raise ValueError(f"Unexpected SHA-256 for {path.name}")


def sign(bundle, keystore, alias, bundle_sha, cert_sha):
    if alias.lower() == "androiddebugkey":
        raise ValueError("Use the Play upload key")
    if keystore.is_relative_to(Path(__file__).resolve().parents[2]):
        raise ValueError("Keep the key outside the checkout")
    output = bundle.with_name("focus-timer-upload.aab")
    if output.exists():
        raise FileExistsError(output)
    with TemporaryDirectory(dir=bundle.parent) as tmp:
        stage = Path(tmp)
        source = stage / "reviewed.aab"
        shutil.copyfile(bundle, source)
        check_digest(source, bundle_sha)
        with ZipFile(source) as archive:
            if not {"BundleConfig.pb", "base/manifest/AndroidManifest.xml"} <= set(archive.namelist()):
                raise ValueError("Expected an Android App Bundle")
            if any(name.upper().startswith("META-INF/") and name.upper().endswith(".SF")
                   for name in archive.namelist()):
                raise ValueError("Bundle already signed")

        # JDK tools prompt for credentials directly. Validate the public certificate
        # before signing, then verify every signed entry against this certificate.
        cert = stage / "upload.cer"
        subprocess.run(["keytool", "-exportcert", "-keystore", keystore, "-alias", alias,
                        "-file", cert], check=True)
        check_digest(cert, cert_sha)
        signed = stage / "signed.aab"
        subprocess.run(["jarsigner", "-keystore", keystore, "-signedjar", signed,
                        source, alias], check=True)
        # This temporary trust store holds only the pinned PUBLIC certificate.
        trust = ["-keystore", stage / "public.p12", "-storepass", "public"]
        subprocess.run(["keytool", "-importcert", "-noprompt", *trust,
                        "-alias", "upload", "-file", cert], check=True)
        subprocess.run(["jarsigner", "-verify", "-strict", *trust, signed, "upload"], check=True)
        output.hardlink_to(signed)  # Publish only a verified file, without overwriting.
    print(f"{sha256(output.read_bytes()).hexdigest()}  {output}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", type=Path)
    parser.add_argument("keystore", type=Path)
    parser.add_argument("alias")
    parser.add_argument("--bundle-sha256", required=True)
    parser.add_argument("--certificate-sha256", required=True)
    args = parser.parse_args()
    if not sys.stdin.isatty():
        parser.error("Use a private interactive terminal for JDK password prompts")
    sign(args.bundle.resolve(strict=True), args.keystore.resolve(strict=True), args.alias,
         args.bundle_sha256, args.certificate_sha256)

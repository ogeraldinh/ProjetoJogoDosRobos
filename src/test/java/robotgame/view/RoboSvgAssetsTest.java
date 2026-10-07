package robotgame.view;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoboSvgAssetsTest {
    private static final List<String> ASSETS = List.of(
            "/robotgame-assets/blue-robot.svg",
            "/robotgame-assets/robot-red.svg",
            "/robotgame-assets/robot-green.svg",
            "/robotgame-assets/robot-yellow.svg",
            "/robotgame-assets/robot-black.svg",
            "/robotgame-assets/robot-orange.svg",
            "/robotgame-assets/robot-purple.svg");

    @Test
    void todosOsRobosDevemSerRasterizadosDoClasspath() throws Exception {
        for (String arquivo : ASSETS) {
            try (InputStream svg = getClass().getResourceAsStream(arquivo);
                    ByteArrayOutputStream png = new ByteArrayOutputStream()) {
                assertNotNull(svg, "Asset não encontrado: " + arquivo);

                PNGTranscoder transcoder = new PNGTranscoder();
                transcoder.addTranscodingHint(PNGTranscoder.KEY_WIDTH, 256f);
                transcoder.addTranscodingHint(PNGTranscoder.KEY_HEIGHT, 256f);
                transcoder.transcode(new TranscoderInput(svg), new TranscoderOutput(png));

                assertTrue(png.size() > 0, "Asset não gerou imagem: " + arquivo);
            }
        }
    }
}
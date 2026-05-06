package io.github.ldev22;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class GameScreen extends ScreenAdapter {
    private final BitmapFont font;
    private static final float WORLD_WIDTH = 16f;
    private static final float WORLD_HEIGHT = 9f;
    private final Batch batch;
    private final Texture backGround = new Texture(Gdx.files.internal("bgd.png"));
    private final Texture playerTexture = new Texture(Gdx.files.internal("player.png"));
    private final Texture enemyTexture = new Texture(Gdx.files.internal("slime.png"));
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("nightsplitter.mp3"));
    private final Sound slashSfx = Gdx.audio.newSound(Gdx.files.internal("slash.wav"));

    private final Array<Texture> attackTextures = loadAttackTextures();
    private final Animation<Texture> attackAnimation = new Animation<>(1/12f, attackTextures);
    private final Viewport gameViewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT);
    private final Viewport uiViewport = new ScreenViewport();
    private Vector2 inputMovement = new Vector2();
    private final GlyphLayout layout = new GlyphLayout();
    private final Player player = new Player(
        WORLD_WIDTH /2, WORLD_HEIGHT /2, gameViewport, playerTexture, attackAnimation, slashSfx
    );

    private final Array<Enemy> enemies = new Array<>();
    private float enemySpawnTimer = 0f;
    private static final float ENEMY_SPAWN_INTERVAL = 1.5f;
    private static final float DAMAGE_PER_HIT = 1f;
    private int score = 0;
    public GameScreen(GdxGame game){
        this.batch = game.getBatch();
        this.font = game.getFont();
        backGround.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
    }

    private Array<Texture> loadAttackTextures(){
        Array<Texture> textures = new Array<>();
        for(int i = 0; i <= 13; i++){
            textures.add(new Texture(Gdx.files.internal(String.format("slash_%02d.png", i))));
        }
        return textures;
    }

    @Override
    public void resize(int width, int height) {
        gameViewport.update(width, height, true);
        uiViewport.update(width, height, true);
    }

    @Override
    public void show() {
        resetGame();
    }

    private void resetGame() {
        player.reset(WORLD_WIDTH / 2, WORLD_HEIGHT / 2);
        enemies.clear();
        enemySpawnTimer = 0f;
        score = 0;
        music.stop();
        music.setLooping(true);
        music.play();
    }

    private void processInput(){
        inputMovement.setZero();
        if(Gdx.input.isKeyPressed(Input.Keys.W)){
            inputMovement.y += 1;
        }else if(Gdx.input.isKeyPressed(Input.Keys.A)){
            inputMovement.x -= 1;
        }else if(Gdx.input.isKeyPressed(Input.Keys.S)){
            inputMovement.y -= 1;
        }else if(Gdx.input.isKeyPressed(Input.Keys.D)){
            inputMovement.x += 1;
        }
        inputMovement.nor();
        player.changeDirection(inputMovement);
    }
    @Override
    public void render(float delta) {
        if(player.isAlive()){
            processInput();
            checkCollisions(delta);
            updateLogic(delta);
            draw();
        }else if(Gdx.input.isKeyPressed(Input.Keys.R)){
            resetGame();

        }
    }

    private void checkCollisions(float delta) {
        for(Attack attack : player.getAttacks()){
            Array.ArrayIterator<Enemy> iterator = enemies.iterator();
            while(iterator.hasNext()){
                Enemy enemy = iterator.next();
                if(attack.overlaps(enemy)){
                    iterator.remove();
                    ++score;
                }
            }
        }
        int numHits = 0;
        for(Enemy enemy : enemies){
            if(player.overlaps(enemy)){
                ++numHits;
            }
        }

        if(numHits > 0){
            player.subLife(DAMAGE_PER_HIT * numHits * delta);
        }
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);

        gameViewport.apply();
        batch.setProjectionMatrix(gameViewport.getCamera().combined);
        this.batch.begin();
        drawBackground();
        for(Enemy enemy : enemies){
            enemy.draw(batch);
        }
        for(Attack attack : player.getAttacks()){
            attack.draw(batch);
        }
        player.draw(batch);
        this.batch.end();

        uiViewport.apply();
        batch.setProjectionMatrix(uiViewport.getCamera().combined);
        this.batch.begin();
        font.draw(batch, "Life: " + player.getLife(), 20, uiViewport.getWorldHeight() - 60);
        font.draw(batch, "Score: " + score, 20, uiViewport.getWorldHeight() - 20);
        if(player.isDead()){
            layout.setText(font, "GAME OVER");

            font.draw(batch, layout, uiViewport.getWorldWidth() / 2 - layout.width / 2, uiViewport.getWorldHeight() / 2);
            layout.setText(font, "Press R to restart");
            font.draw(batch, layout, uiViewport.getWorldWidth() / 2, uiViewport.getWorldHeight() / 2 - 50);
        }
        this.batch.end();
    }
    private void updateLogic(float deltaTime){
        player.update(deltaTime);
        enemySpawnTimer += deltaTime;
        if(enemySpawnTimer >= ENEMY_SPAWN_INTERVAL){
            enemySpawnTimer = 0f;
            Enemy enemy = Enemy.spawn(gameViewport, enemyTexture, player);
            enemies.add(enemy);
        }
        for(Enemy enemy : enemies){
            enemy.update(deltaTime);
        }
    }

    private void drawBackground() {
        float u2 = gameViewport.getWorldWidth() / WORLD_WIDTH;
        float v2 = gameViewport.getWorldHeight() / WORLD_HEIGHT;
        batch.draw(backGround, 0, 0,
            gameViewport.getWorldWidth(),
            gameViewport.getWorldHeight(),
            0,0, u2, v2);
    }

    @Override
    public void dispose() {
        backGround.dispose();
        playerTexture.dispose();
        enemyTexture.dispose();
        attackTextures.forEach(Texture::dispose);
        music.dispose();
        slashSfx.dispose();
    }
}

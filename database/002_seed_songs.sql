INSERT INTO songs (song_name, artist_name, album, duration)
SELECT seed.song_name, seed.artist_name, seed.album, seed.duration
FROM (
    SELECT 'Blinding Lights' AS song_name, 'The Weeknd' AS artist_name,
           'After Hours' AS album, '3:20' AS duration
    UNION ALL SELECT 'Shape of You', 'Ed Sheeran', '÷ (Divide)', '3:53'
    UNION ALL SELECT 'Starboy', 'The Weeknd', 'Starboy', '3:50'
    UNION ALL SELECT 'Levitating', 'Dua Lipa', 'Future Nostalgia', '3:23'
    UNION ALL SELECT 'Perfect', 'Ed Sheeran', '÷ (Divide)', '4:23'
    UNION ALL SELECT 'As It Was', 'Harry Styles', 'Harry''s House', '2:47'
    UNION ALL SELECT 'Counting Stars', 'OneRepublic', 'Native', '4:17'
    UNION ALL SELECT 'Memories', 'Maroon 5', 'Jordi', '3:09'
    UNION ALL SELECT 'Stay', 'The Kid LAROI & Justin Bieber', 'F*CK LOVE 3: OVER YOU', '2:21'
    UNION ALL SELECT 'Attention', 'Charlie Puth', 'Voicenotes', '3:31'
    UNION ALL SELECT 'Save Your Tears', 'The Weeknd', 'After Hours', '3:35'
    UNION ALL SELECT 'Can''t Feel My Face', 'The Weeknd', 'Beauty Behind the Madness', '3:33'
    UNION ALL SELECT 'Don''t Start Now', 'Dua Lipa', 'Future Nostalgia', '3:03'
    UNION ALL SELECT 'Shake It Off', 'Taylor Swift', '1989', '3:39'
    UNION ALL SELECT 'Anti-Hero', 'Taylor Swift', 'Midnights', '3:20'
    UNION ALL SELECT 'Cruel Summer', 'Taylor Swift', 'Lover', '2:58'
    UNION ALL SELECT 'Blank Space', 'Taylor Swift', '1989', '3:51'
    UNION ALL SELECT 'Watermelon Sugar', 'Harry Styles', 'Fine Line', '2:54'
    UNION ALL SELECT 'Apologize', 'OneRepublic', 'Dreaming Out Loud', '3:28'
    UNION ALL SELECT 'I Ain''t Worried', 'OneRepublic', 'Top Gun: Maverick', '2:28'
    UNION ALL SELECT 'Sugar', 'Maroon 5', 'V', '3:55'
    UNION ALL SELECT 'Girls Like You', 'Maroon 5', 'Red Pill Blues', '3:35'
    UNION ALL SELECT 'Viva la Vida', 'Coldplay', 'Viva la Vida or Death and All His Friends', '4:02'
    UNION ALL SELECT 'Yellow', 'Coldplay', 'Parachutes', '4:26'
    UNION ALL SELECT 'A Sky Full of Stars', 'Coldplay', 'Ghost Stories', '4:27'
    UNION ALL SELECT 'Just the Way You Are', 'Bruno Mars', 'Doo-Wops & Hooligans', '3:40'
    UNION ALL SELECT 'Locked Out of Heaven', 'Bruno Mars', 'Unorthodox Jukebox', '3:53'
    UNION ALL SELECT 'Sorry', 'Justin Bieber', 'Purpose', '3:20'
    UNION ALL SELECT 'Love Yourself', 'Justin Bieber', 'Purpose', '3:53'
    UNION ALL SELECT 'bad guy', 'Billie Eilish', 'When We All Fall Asleep, Where Do We Go?', '3:14'
    UNION ALL SELECT 'What Was I Made For?', 'Billie Eilish', 'Barbie The Album', '3:42'
    UNION ALL SELECT 'Do I Wanna Know?', 'Arctic Monkeys', 'AM', '4:32'
    UNION ALL SELECT '505', 'Arctic Monkeys', 'Favourite Worst Nightmare', '4:13'
    UNION ALL SELECT 'Closer', 'The Chainsmokers', 'Collage', '4:04'
    UNION ALL SELECT 'Something Just Like This', 'The Chainsmokers & Coldplay', 'Memories...Do Not Open', '4:07'
    UNION ALL SELECT 'Circles', 'Post Malone', 'Hollywood''s Bleeding', '3:35'
    UNION ALL SELECT 'Sunflower', 'Post Malone & Swae Lee', 'Spider-Man: Into the Spider-Verse', '2:38'
    UNION ALL SELECT 'The Hills', 'The Weeknd', 'Beauty Behind the Madness', '4:02'
    UNION ALL SELECT 'Somebody That I Used to Know', 'Gotye feat. Kimbra', 'Making Mirrors', '4:04'
    UNION ALL SELECT 'Stressed Out', 'Twenty One Pilots', 'Blurryface', '3:22'
    UNION ALL SELECT 'Riptide', 'Vance Joy', 'Dream Your Life Away', '3:24'
    UNION ALL SELECT 'Take on Me', 'a-ha', 'Hunting High and Low', '3:48'
    UNION ALL SELECT 'Mr. Brightside', 'The Killers', 'Hot Fuss', '3:42'
    UNION ALL SELECT 'Seven Nation Army', 'The White Stripes', 'Elephant', '3:52'
    UNION ALL SELECT 'Birds of a Feather', 'Billie Eilish', 'Hit Me Hard and Soft', '3:30'
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM songs existing
    WHERE LOWER(existing.song_name) = LOWER(seed.song_name)
);

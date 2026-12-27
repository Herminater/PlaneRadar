import { useState, useEffect, useRef } from 'react';

function PlaneTracker() {
  const [drawn, setDrawn] = useState([]);    // what's on screen (smoothed positions)
  const [loading, setLoading] = useState(true); 
  const targetRef = useRef([]);    
  const [pathEdges, setPathEdges] = useState(new Set()); // set over edges på kortet
  const [pathNodes, setPathNodes] = useState(new Set());  // set over nodes på kortet
  const [endpoints, setEndpoints] = useState({ start: null, end: null }); // 

  // Polling: fetch, store the result in the ref, schedule the next fetch
  useEffect(() => {
    let cancelled = false;
    let timeoutId;

    const fetchPlanesAndPath = async () => { 
      try {
        const response1 = await fetch('http://localhost:8080/api/planes');
        const response2 = await fetch('http://localhost:8080/api/shortestPath');
        
        if (!response1.ok ||!response2.ok) throw new Error('Failed to fetch planes');

        targetRef.current = await response1.json();
        const data = await response2.json();
        const pathId = data.map(plane => plane.id); // vi tager og kun kigger på plane ID
        const newPathEdges = new Set();

        for (let i = 0; i < pathId.length - 1; i++) { // vi laver paths mellem 
          newPathEdges.add(`${pathId[i]}-${pathId[i + 1]}`);
          newPathEdges.add(`${pathId[i + 1]}-${pathId[i]}`);
        }

        if (!cancelled) {
          setPathEdges(newPathEdges);
          setPathNodes(new Set(pathId));
          setEndpoints(
            pathId.length > 0
              ? { start: pathId[0], end: pathId[pathId.length - 1] }
              : { start: null, end: null }
          );
        }

      } catch (err) {
        console.error('Fejl:', err);
      } finally {
        if (!cancelled) {
          setLoading(false);
          timeoutId = setTimeout(fetchPlanesAndPath, 100);
        }
      }
    };

    fetchPlanesAndPath();
    return () => { cancelled = true; clearTimeout(timeoutId); };
  }, []);

  // Animation: every frame, move each dot 20% of the way toward its target
  useEffect(() => {
    let raf;
    const tick = () => {
      setDrawn(prev =>
        targetRef.current.map((t, i) => { // vi mapper: t er current pos, p bliver tidligere
          const p = prev[i] ?? t;     
          return {
            ...t,// retunerer dataene for nuværende position til setdrawn som tegner dem
            posX: p.posX + (t.posX - p.posX) * 0.2,
            posY: p.posY + (t.posY - p.posY) * 0.2,
          };
        })
      );
      raf = requestAnimationFrame(tick);
    };
    raf = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(raf);
  }, []);

  if (loading) {
    return <p>Loading planes...</p>;
  }

  return (
    <div>
      <div
        style={{
          position: "relative",
          width: "100%",
          height: "100vh",
          background: "#0b1d33",
          overflow: "hidden",
        }}
      >
        {/* Lines layer: one line for every pair of planes, drawn behind the circles */}
       <svg
          viewBox="0 0 100 100"
          preserveAspectRatio="none"
          style={{
            position: "absolute",
            inset: 0,
            width: "100%",
            height: "100%",
            pointerEvents: "none",
          }}
        >
          {(() => {
            const lines = drawn.flatMap((a, i) => // vi mapper fly a til et index
              drawn.slice(i + 1).map((b, j) => ({ // vi tager næste index og resten af flyene derfra
                key: `${i}-${i + 1 + j}`,         // så basically bare et for i for j loop
                a,                                // vi retunerer en liste over edges og om de ligger på shortest path
                b,
                onPath: pathEdges.has(`${a.id}-${b.id}`),
              }))
            );
            // Non-path lines first, path lines last so they render on top
            lines.sort((x, y) => x.onPath - y.onPath);

            return lines.map(({ key, a, b, onPath }) => ( // endelig retunerer vi linjer i farver afhænigt af path
              <line
                key={key}
                x1={a.posX} y1={a.posY}
                x2={b.posX} y2={b.posY}
                stroke={onPath ? "red" : "rgba(255, 255, 255, 0.3)"}
                strokeWidth={onPath ? 4 : 1}
                vectorEffect="non-scaling-stroke"
              />
            ));
          })()}
        </svg>

        {/* Circles layer */}
        {drawn.map((plane, index) => {
        const onPath = pathNodes.has(plane.id);
        const isEndpoint = plane.id === endpoints.start || plane.id === endpoints.end;
        return (
          <div // laver bare cirkler for hvert fly - og har farve afhængigt af om det på path
            key={index}
            title={`Health: ${plane.health}, Attack: ${plane.attack}`}
            style={{
              position: "absolute",
              left: `${plane.posX}%`,
              top: `${plane.posY}%`,
              width: "50px",
              height: "50px",
              borderRadius: "50%",
              background: isEndpoint ? "dodgerblue" : onPath ? "limegreen" : "tomato",
              transform: "translate(-50%, -50%)",
              zIndex: isEndpoint ? 2 : onPath ? 1 : 0,
            }}
          />
        );
      })}
      </div>
    </div>
  );
}

export default PlaneTracker;
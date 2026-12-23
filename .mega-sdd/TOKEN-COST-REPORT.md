# Token cost report (cost-weighted)

- **Raw tokens:** 11.1M (11,140,138)
- **Cost-weighted:** 1.6M (1,626,375) cost-equivalent input tokens
- **Overstatement:** raw is **6.85x** the real cost (cache_read bills 0.1x; output 5x). Judge spend by the cost-weighted number.

| Token type | weight | raw | cost-weighted |
|---|---:|---:|---:|
| input_tokens | x1.00 | 415,762 | 415,762 |
| cache_creation_input_tokens | x1.25 | 0 | 0 |
| cache_read_input_tokens | x0.10 | 10,696,177 | 1,069,618 |
| output_tokens | x5.00 | 28,199 | 140,995 |

## By skill (cost-weighted, descending)

| Skill | turns | raw | cost-weighted | % of cost |
|---|---:|---:|---:|---:|
| mega-sdd:mega-sdd | 117 | 11,140,138 | 1,626,375 | 100.0% |

> Cost weights are Opus price ratios relative to 1 uncached input token (input x1, cache_creation x1.25, cache_read x0.1, output x5). The cost-weighted total is a price-faithful unit, not a raw count.
